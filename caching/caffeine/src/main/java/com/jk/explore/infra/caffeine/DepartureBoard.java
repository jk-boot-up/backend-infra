package com.jk.explore.infra.caffeine;

import com.github.benmanes.caffeine.cache.Ticker;
import java.time.Duration;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.atomic.AtomicLong;

/** A morning at an airport information desk that remembers its answers. */
public final class DepartureBoard {

    private DepartureBoard() {
    }

    public static void main(String[] args) throws Exception {
        System.out.print(run());
    }

    public static String run() throws Exception {
        Story story = new Story();
        AtomicLong now = new AtomicLong();
        Ticker clock = now::get;

        ControlTower tower = new ControlTower();
        tower.assign("LH100", "A4");
        InformationDesk desk = new InformationDesk(tower, 100, Duration.ofMinutes(5), clock);

        story.moment("THE SAME QUESTION ALL MORNING");
        for (int passenger = 1; passenger <= 4; passenger++) {
            int before = tower.calls();
            String gate = desk.gate("LH100");
            story.say("passenger " + passenger + ": gate " + gate
                    + (tower.calls() > before ? "  (phoned the tower)" : "  (read from the card)"));
        }

        story.moment("FIFTY PASSENGERS AT ONCE");
        tower.assign("BA200", "B7");
        int before = tower.calls();
        Set<String> answers = new HashSet<>();
        try (var crowd = Executors.newVirtualThreadPerTaskExecutor()) {
            List<Future<String>> asked = new ArrayList<>();
            for (int i = 0; i < 50; i++) {
                asked.add(crowd.submit(() -> desk.gate("BA200")));
            }
            for (Future<String> answer : asked) {
                answers.add(answer.get());
            }
        }
        story.say("answers given: 50, all the same: " + answers);
        story.say("phone calls to the tower: " + (tower.calls() - before));

        story.moment("THE GATE CHANGES");
        tower.assign("LH100", "C1");
        story.say("the tower moved the flight to C1, the card says: " + desk.gate("LH100") + "  <- WRONG GATE");
        desk.gateChanged("LH100", "C1");
        story.say("cross out the old answer, ask again: " + desk.gate("LH100"));

        story.moment("ANSWERS GROW OLD");
        tower.assign("LH100", "C9");
        now.addAndGet(Duration.ofMinutes(4).toNanos());
        story.say("4 minutes later the card says: " + desk.gate("LH100"));
        now.addAndGet(Duration.ofMinutes(2).toNanos());
        story.say("6 minutes later the desk asks again: " + desk.gate("LH100"));

        story.moment("THE CARD IS FULL");
        InformationDesk smallCard = new InformationDesk(tower, 10, Duration.ofMinutes(5), clock);
        tower.assign("LH100", "C9");
        for (int i = 0; i < 20; i++) {
            smallCard.gate("LH100");
        }
        for (int i = 1; i <= 30; i++) {
            tower.assign("XX" + i, "D" + i);
            smallCard.gate("XX" + i);
            smallCard.gate("LH100");
        }
        story.say("31 flights asked about, answers on the card: " + smallCard.answersOnCard());
        story.say("the flight everyone asks about is still there: " + smallCard.remembers("LH100"));

        story.moment("HOW WELL DID IT GO");
        story.say("answered from the card: " + smallCard.stats().hitCount());
        story.say("phoned the tower: " + smallCard.stats().missCount());
        return story.text();
    }
}
