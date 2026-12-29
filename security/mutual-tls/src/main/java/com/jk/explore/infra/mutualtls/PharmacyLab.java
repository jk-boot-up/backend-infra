package com.jk.explore.infra.mutualtls;

import com.jk.explore.infra.mutualtls.PassOffice.Pass;
import java.util.Set;

/** A pharmacy calls a laboratory for blood test results. Nobody else may listen, and nobody may pretend. */
public final class PharmacyLab {

    private PharmacyLab() {
    }

    public static void main(String[] args) throws Exception {
        System.out.print(run());
    }

    public static String run() throws Exception {
        Story story = new Story();
        PassOffice office = new PassOffice("Health Office");
        PassOffice backyard = new PassOffice("Backyard Office");
        Pass laboratory = office.issue("laboratory", 1);
        Pass pharmacy = office.issue("pharmacy", 1);

        story.moment("SOMEBODY IS LISTENING");
        try (Laboratory open = new Laboratory(); Eavesdropper ear = new Eavesdropper(open.port())) {
            story.say("the pharmacy hears: " + Caller.ask(ear.port()));
            story.say("the man in the middle has read it too: " + ear.hasRead("Mr Lind"));
        }

        story.moment("A SECRET LANGUAGE");
        try (Laboratory lab = new Laboratory(PassOffice.equip(laboratory, office), null);
                Eavesdropper ear = new Eavesdropper(lab.port())) {
            story.say("the pharmacy hears: " + Caller.ask(ear.port(), PassOffice.equip(null, office)));
            story.say("the man in the middle has read it too: " + ear.hasRead("Mr Lind"));
        }

        story.moment("IS THIS REALLY THE LABORATORY");
        try (Laboratory pretender = new Laboratory(PassOffice.equip(backyard.issue("laboratory", 1), backyard), null)) {
            story.say("a stranger answers, with a home-made pass: " + Caller.ask(pretender.port(), PassOffice.equip(null, office)));
        }

        try (Laboratory lab = new Laboratory(PassOffice.equip(laboratory, office), Set.of("pharmacy"))) {
            story.moment("AND WHO ARE YOU");
            story.say("a caller without a pass: " + Caller.ask(lab.port(), PassOffice.equip(null, office)));
            story.say("a caller with a home-made pass: "
                    + Caller.ask(lab.port(), PassOffice.equip(backyard.issue("pharmacy", 1), office)));
            story.say("the pharmacy: " + Caller.ask(lab.port(), PassOffice.equip(pharmacy, office)));

            story.moment("A REAL PASS IS NOT ENOUGH");
            story.say("the flower shop has a genuine pass: " + Caller.ask(lab.port(), PassOffice.equip(office.issue("flower shop", 1), office)));

            story.moment("THE PASS RUNS OUT");
            story.say("the pharmacy, with last month's pass: "
                    + Caller.ask(lab.port(), PassOffice.equip(office.issue("pharmacy", -1), office)));
            story.say("with a new one: " + Caller.ask(lab.port(), PassOffice.equip(office.issue("pharmacy", 1), office)));
        }
        return story.text();
    }
}
