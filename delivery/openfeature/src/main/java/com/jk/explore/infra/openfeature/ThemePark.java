package com.jk.explore.infra.openfeature;

import dev.openfeature.sdk.Client;
import dev.openfeature.sdk.ImmutableContext;
import dev.openfeature.sdk.OpenFeatureAPI;
import dev.openfeature.sdk.Value;
import java.util.Map;
import java.util.stream.IntStream;

/** A theme park has built a new ride. It is finished, but should it open for everybody on the first day? */
public final class ThemePark {

    private ThemePark() {
    }

    public static void main(String[] args) throws Exception {
        System.out.print(run());
    }

    public static String run() throws Exception {
        Story story = new Story();
        Switchboard board = new Switchboard();
        OpenFeatureAPI park = OpenFeatureAPI.getInstance();
        try {
            park.setProviderAndWait("park", board.provider());
            Client gate = park.getClient("park");

            story.moment("BUILT, BUT NOT OPEN");
            story.say("the new ride stands in the park, Pia may ride: " + mayRide(gate, guest("Pia")));

            story.moment("ONLY FOR THOSE WHO WORK HERE");
            board.forStaff();
            story.say("Tim works here: " + mayRide(gate, staff("Tim")) + ", Pia is a guest: " + mayRide(gate, guest("Pia")));

            story.moment("A FEW GUESTS FIRST");
            board.forSomeOfAHundred(10);
            long some = open(gate);
            story.say("ten of a hundred, of 10000 guests may ride: " + (some > 850 && some < 1150 ? "about 1000" : String.valueOf(some)));
            story.say("the same guests on the second day: " + (IntStream.range(0, 1000)
                    .allMatch(i -> mayRide(gate, guest("guest " + i)) == Switchboard.place("guest " + i) < 10)));
            board.forSomeOfAHundred(50);
            story.say("half of them now, everybody from before is still in: " + IntStream.range(0, 1000)
                    .filter(i -> Switchboard.place("guest " + i) < 10).allMatch(i -> mayRide(gate, guest("guest " + i))));

            story.moment("THE WHEEL SQUEAKS");
            story.say("open for " + (open(gate) > 4500 ? "about 5000" : "too few") + " guests");
            board.forEverybody(false);
            story.say("one switch, no building work, open for " + open(gate) + " guests");

            story.moment("THE SWITCH ROOM DOES NOT ANSWER");
            Client lost = park.getClient("park");
            story.say("a switch that nobody knows, the ride stays: "
                    + (lost.getBooleanValue("no-such-switch", false, guest("Pia")) ? "open" : "closed, as agreed beforehand"));

            story.moment("WHICH SONG DO THEY LIKE");
            long pirates = IntStream.range(0, 10_000)
                    .filter(i -> gate.getStringValue(Switchboard.SONG, "the old waltz", guest("guest " + i)).equals("the pirate song")).count();
            story.say("two songs, both are heard by about half of the guests: " + (pirates > 4700 && pirates < 5300));

            story.moment("TAKE OLD SWITCHES AWAY");
            Switchboard.Diary diary = new Switchboard.Diary();
            Client watched = park.getClient("park");
            watched.addHooks(diary);
            board.forEverybody(true);
            mayRide(watched, guest("Pia"));
            mayRide(watched, guest("Tim"));
            story.say("the diary says: " + diary.lines());
            story.say("open for everybody for months, so the switch can go: " + (open(gate) == 10_000));
        } finally {
            park.shutdown();
        }
        return story.text();
    }

    private static boolean mayRide(Client gate, ImmutableContext guest) {
        return gate.getBooleanValue(Switchboard.NEW_RIDE, false, guest);
    }

    private static long open(Client gate) {
        return IntStream.range(0, 10_000).filter(i -> mayRide(gate, guest("guest " + i))).count();
    }

    private static ImmutableContext guest(String name) {
        return new ImmutableContext(name);
    }

    private static ImmutableContext staff(String name) {
        return new ImmutableContext(name, Map.of("staff", new Value(true)));
    }
}
