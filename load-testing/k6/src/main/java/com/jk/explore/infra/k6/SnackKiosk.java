package com.jk.explore.infra.k6;

/** A football stadium, a small snack kiosk, and a rehearsal for half-time before the real crowd comes. */
public final class SnackKiosk {

    private static final int SECONDS = 4;

    private SnackKiosk() {
    }

    public static void main(String[] args) throws Exception {
        System.out.print(run());
    }

    public static String run() throws Exception {
        Story story = new Story();
        try (Visitors visitors = new Visitors()) {
            try (Kiosk kiosk = new Kiosk(2, false)) {
                story.moment("A QUIET AFTERNOON");
                Visitors.Result quiet = visitors.everySecond(5, SECONDS, kiosk);
                story.say("5 customers a second, 2 sellers, promise kept: " + yes(quiet));
                story.say("95 of 100 are served within 300 ms: " + (quiet.slowest5Percent() < 300));

                story.moment("HALF-TIME");
                Visitors.Result rush = visitors.everySecond(80, SECONDS, kiosk);
                story.say("80 customers a second, promise kept: " + yes(rush));
                story.say("95 of 100 are served within one second: " + (rush.slowest5Percent() < 1000));
            }

            story.moment("WHERE IS THE LIMIT");
            for (int customers : new int[] {10, 20, 30, 60}) {
                try (Kiosk kiosk = new Kiosk(2, false)) {
                    story.say(customers + " a second: " + (visitors.everySecond(customers, SECONDS, kiosk).promiseKept() == 0
                            ? "fine" : "the line grows and grows"));
                }
            }

            story.moment("TWO MORE SELLERS");
            try (Kiosk kiosk = new Kiosk(4, false)) {
                story.say("60 a second, 4 sellers: " + (visitors.everySecond(60, SECONDS, kiosk).promiseKept() == 0
                        ? "fine" : "the line grows and grows"));
            }

            story.moment("THE AVERAGE HIDES IT");
            try (Kiosk kiosk = new Kiosk(4, true)) {
                Visitors.Result coffee = visitors.everySecond(20, SECONDS, kiosk);
                story.say("every tenth customer waits for the coffee machine");
                story.say("the average is under 300 ms: " + (coffee.average() < 300));
                story.say("the slowest 5 of 100 wait more than 600 ms: " + (coffee.slowest5Percent() > 600));
                story.say("promise kept: " + yes(coffee));
            }
        }
        return story.text();
    }

    private static String yes(Visitors.Result result) {
        return result.promiseKept() == 0 ? "yes" : "no";
    }
}
