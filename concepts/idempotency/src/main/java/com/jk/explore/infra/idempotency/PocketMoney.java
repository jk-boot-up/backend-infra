package com.jk.explore.infra.idempotency;

import static com.jk.explore.infra.idempotency.BadLine.Breaks.AFTER_THE_BANK;
import static com.jk.explore.infra.idempotency.BadLine.Breaks.BEFORE_THE_BANK;
import static com.jk.explore.infra.idempotency.BadLine.Breaks.NEVER;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

/** Grandma sends ten coins of pocket money through a connection that keeps breaking. */
public final class PocketMoney {

    private static final long ONE_DAY = 24;

    private PocketMoney() {
    }

    public static void main(String[] args) throws Exception {
        System.out.print(run());
    }

    public static String run() throws Exception {
        Story story = new Story();

        story.moment("THE LINE GOES DEAD");
        Bank first = new Bank(ONE_DAY);
        String answer = BadLine.call(BEFORE_THE_BANK, () -> first.send("Leo", 10));
        story.say("the question is lost: Grandma hears " + heard(answer) + ", Leo has " + first.coins("Leo"));
        answer = BadLine.call(AFTER_THE_BANK, () -> first.send("Leo", 10));
        story.say("the answer is lost:   Grandma hears " + heard(answer) + ", Leo has " + first.coins("Leo"));

        story.moment("SHE TRIES AGAIN");
        BadLine.callUntilAnswered(() -> first.send("Leo", 10), NEVER);
        story.say("Grandma wanted to send 10, Leo has " + first.coins("Leo") + "  <- PAID TWICE");

        story.moment("A NUMBER ON THE SLIP");
        Bank bank = new Bank(ONE_DAY);
        answer = BadLine.callUntilAnswered(() -> bank.send("slip-81", "Leo", 10),
                BEFORE_THE_BANK, AFTER_THE_BANK, AFTER_THE_BANK, NEVER);
        story.say("the same slip, tried 4 times: " + answer);
        story.say("Leo has " + bank.coins("Leo"));

        story.moment("TWO CLICKS AT ONCE");
        Set<String> answers = new TreeSet<>();
        try (var fingers = Executors.newVirtualThreadPerTaskExecutor()) {
            List<Future<String>> clicks = new ArrayList<>();
            for (int i = 0; i < 20; i++) {
                clicks.add(fingers.submit(() -> bank.send("slip-82", "Mia", 10)));
            }
            for (Future<String> click : clicks) {
                answers.add(click.get());
            }
        }
        story.say("20 clicks in the same moment, answers: " + answers);
        story.say("Mia has " + bank.coins("Mia"));

        story.moment("AN OLD NUMBER, A NEW WISH");
        story.say("slip-81 again, but for 50 coins: " + bank.send("slip-81", "Leo", 50));
        story.say("a real second gift gets its own number: " + bank.send("slip-83", "Leo", 5) + ", Leo has "
                + bank.coins("Leo"));

        story.moment("SOME WISHES ARE SAFE ANYWAY");
        for (int i = 0; i < 3; i++) {
            bank.setMonthlyAmount("Leo", 20);
        }
        story.say("\"make it 20 a month\", said 3 times: " + bank.monthlyAmount("Leo"));
        Bank careless = new Bank(ONE_DAY);
        for (int i = 0; i < 3; i++) {
            careless.send("Leo", 20);
        }
        story.say("\"add 20\", said 3 times: " + careless.coins("Leo"));

        story.moment("HOW LONG TO REMEMBER");
        bank.hoursPass(23);
        bank.send("slip-81", "Leo", 10);
        story.say("slip-81 again after 23 hours: Leo has " + bank.coins("Leo"));
        bank.hoursPass(2);
        bank.send("slip-81", "Leo", 10);
        story.say("slip-81 again after 25 hours: Leo has " + bank.coins("Leo") + "  <- FORGOTTEN, PAID AGAIN");
        return story.text();
    }

    private static String heard(String answer) {
        return answer == null ? "nothing" : answer;
    }
}
