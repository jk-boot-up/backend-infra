package com.jk.explore.infra.jwt;

import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.KeyPair;

/** A funfair with many rides. Some are only for older children, and nobody wants to check birthdays all day long. */
public final class Funfair {

    private Funfair() {
    }

    public static void main(String[] args) throws Exception {
        System.out.print(run());
    }

    public static String run() throws Exception {
        Story story = new Story();
        KeyPair keys = Stamp.newKeys();
        Booth booth = new Booth(Stamp.twoKeys(keys.getPublic(), keys.getPrivate()));
        Stamp checkOnly = Stamp.twoKeys(keys.getPublic(), null);
        Ride carousel = new Ride(checkOnly, 3);
        Ride ghostTrain = new Ride(checkOnly, 12);

        story.moment("ASK THE BOOTH EVERY TIME");
        for (int i = 0; i < 100; i++) {
            booth.howOldIs("Mia");
        }
        story.say("100 rides, and the telephone in the booth rang " + booth.questions() + " times");

        story.moment("A PASS THAT SPEAKS FOR ITSELF");
        String mia = booth.handOut(new Pass("Mia", 9, 60));
        story.say("parts of the pass: " + mia.split("\\.").length + ", it begins with " + mia.substring(0, 5));
        story.say("carousel: " + carousel.mayRide(mia, 5));
        story.say("ghost train, from 12: " + ghostTrain.mayRide(mia, 5));
        story.say("calls to the booth: 0");

        story.moment("EVERYBODY CAN READ IT");
        story.say("without any key: " + Pass.decode(mia.split("\\.")[1]));

        story.moment("MIA MAKES HERSELF OLDER");
        String[] parts = mia.split("\\.");
        String older = parts[0] + "." + Pass.encode(new Pass("Mia", 12, 60).json()) + "." + parts[2];
        story.say("the pass now says " + Pass.read(older).age() + ", ghost train: " + ghostTrain.mayRide(older, 5));
        String noStamp = Pass.encode("{\"alg\":\"none\",\"typ\":\"JWT\"}") + "." + Pass.encode(new Pass("Mia", 12, 60).json()) + ".";
        story.say("a pass that says 'I need no stamp': " + ghostTrain.mayRide(noStamp, 5));

        story.moment("WHO OWNS THE STAMP");
        Stamp shared = Stamp.oneSecret("only-for-this-local-lab-funfair!".getBytes(StandardCharsets.UTF_8));
        String made = new Booth(shared).handOut(new Pass("Friend", 99, 60));
        story.say("one secret for all: the man at the carousel makes a pass for a friend, ghost train: "
                + new Ride(shared, 12).mayRide(made, 5));
        story.say("two keys: he has only the one for checking, he can make a pass: " + canStamp(checkOnly));

        story.moment("THE PASS RUNS OUT");
        story.say("after 59 minutes: " + carousel.mayRide(mia, 59));
        story.say("after 60 minutes: " + carousel.mayRide(mia, 60));

        story.moment("A LOST PASS");
        story.say("somebody finds Mia's pass, carousel: " + carousel.mayRide(mia, 20));
        carousel.doNotAccept(mia);
        story.say("her mother calls, the pass is put on a list: " + carousel.mayRide(mia, 21));
        return story.text();
    }

    private static boolean canStamp(Stamp stamp) throws Exception {
        try {
            new Booth(stamp).handOut(new Pass("Friend", 99, 60));
            return true;
        } catch (GeneralSecurityException onlyForChecking) {
            return false;
        }
    }
}
