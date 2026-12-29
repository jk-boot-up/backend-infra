package com.jk.explore.infra.ratelimiting;

import java.util.ArrayList;
import java.util.List;

/** A water slide that is safe for ten people a minute, and a hot afternoon with a school class. */
public final class WaterSlide {

    private static final long SECOND = 1_000;
    private static final long MINUTE = 60 * SECOND;

    private WaterSlide() {
    }

    public static void main(String[] args) {
        System.out.print(run());
    }

    public static String run() {
        Story story = new Story();

        story.moment("NOBODY AT THE STAIRS");
        story.say("30 children arrive at once, sliding at the same moment: 30, safe: 10  <- TOO MANY");

        story.moment("COUNT TO TEN EVERY MINUTE");
        Guard counter = new MinuteCounter(10, MINUTE);
        story.say("30 children arrive at once: " + passed(counter, 30, 5 * SECOND) + " slide, 20 are told to come back later");
        Guard trick = new MinuteCounter(10, MINUTE);
        int late = passed(trick, 10, 59 * SECOND);
        int early = passed(trick, 10, 61 * SECOND);
        story.say("10 at second 59 and 10 at second 61: " + (late + early) + " slide within 2 seconds  <- TOO MANY");

        story.moment("LOOK BACK ONE MINUTE");
        LastMinuteList list = new LastMinuteList(10, MINUTE);
        late = passed(list, 10, 59 * SECOND);
        early = passed(list, 10, 61 * SECOND);
        story.say("the same trick: " + late + " slide, then " + early);
        story.say("one minute after the first group: " + passed(list, 10, 119 * SECOND) + " slide");
        story.say("the guard has to remember " + list.remembered() + " times of day for it");

        story.moment("A BASKET OF SWIM RINGS");
        RingBasket basket = new RingBasket(10, 6 * SECOND);
        story.say("the basket is full, 15 children come: " + passed(basket, 15, 0) + " slide");
        story.say("12 seconds later 2 rings are back, 15 children come: " + passed(basket, 15, 12 * SECOND) + " slide");
        story.say("after a quiet hour, 15 children come: " + passed(basket, 15, 3600 * SECOND)
                + " slide, the basket never holds more");

        story.moment("WAIT ON THE STAIRS");
        WaitingStairs stairs = new WaitingStairs(5, 6 * SECOND);
        List<String> slides = new ArrayList<>();
        int away = 0;
        for (int child = 0; child < 8; child++) {
            long at = stairs.join(0);
            if (at < 0) {
                away++;
            } else {
                slides.add(at / SECOND + "s");
            }
        }
        story.say("8 children come at once, they slide at: " + String.join(", ", slides));
        story.say("the stairs are full for: " + away);

        story.moment("ONE WILD VISITOR");
        Guard shared = new RingBasket(10, 6 * SECOND);
        int wild = passed(shared, 50, 0);
        story.say("one basket for all: Max takes " + wild + " rings, Ida gets " + passed(shared, 1, 0) + "  <- UNFAIR");
        GuardPerVisitor own = new GuardPerVisitor(() -> new RingBasket(3, 20 * SECOND));
        int max = 0;
        for (int i = 0; i < 50; i++) {
            max += own.mayPass("Max", 0) ? 1 : 0;
        }
        story.say("a small basket for each: Max takes " + max + ", Ida gets " + (own.mayPass("Ida", 0) ? 1 : 0));

        story.moment("TELL THEM WHEN TO COME BACK");
        RingBasket polite = new RingBasket(1, 6 * SECOND);
        polite.mayPass(0);
        story.say("\"no\" and nothing else: a child asks again every second, " + questions(polite) + " questions");
        RingBasket clear = new RingBasket(1, 6 * SECOND);
        clear.mayPass(0);
        story.say("\"no, come back in " + clear.waitFor(0) / SECOND + " seconds\": 1 more question, and it is a yes: "
                + clear.mayPass(6 * SECOND));
        return story.text();
    }

    /** Asks once a second until the answer is yes. */
    private static int questions(Guard guard) {
        int questions = 1;
        while (!guard.mayPass(questions * SECOND)) {
            questions++;
        }
        return questions;
    }

    static int passed(Guard guard, int people, long now) {
        int passed = 0;
        for (int i = 0; i < people; i++) {
            passed += guard.mayPass(now) ? 1 : 0;
        }
        return passed;
    }
}
