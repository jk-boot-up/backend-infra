package com.jk.explore.infra.outbox;

import java.sql.SQLException;

/** An animal shelter that has to do two things for every adoption: write it in its book, and tell the vet. */
public final class AnimalShelter {

    private AnimalShelter() {
    }

    public static void main(String[] args) throws Exception {
        System.out.print(run());
    }

    public static String run() throws SQLException {
        Story story = new Story();

        story.moment("BOOK FIRST, THEN THE LETTER");
        try (Shelter shelter = new Shelter("bookfirst")) {
            Vet vet = new Vet(false);
            shelter.writeAdoption("Bella");
            story.say("Bella is in the book, then the power fails");
            story.say("adoptions: " + shelter.adoptions() + ", letters at the vet: " + vet.letters() + "  <- NOBODY TOLD THE VET");
        }

        story.moment("LETTER FIRST, THEN THE BOOK");
        try (Shelter shelter = new Shelter("letterfirst")) {
            Vet vet = new Vet(false);
            vet.receive(new Shelter.Letter(1, "Bella has a new home"));
            story.say("the letter is on its way, then the power fails");
            story.say("adoptions: " + shelter.adoptions() + ", letters at the vet: " + vet.letters()
                    + "  <- A LETTER ABOUT NOTHING");
        }

        try (Shelter shelter = new Shelter("outbox")) {
            Vet vet = new Vet(false);
            Courier courier = new Courier(shelter, vet);

            story.moment("A TRAY NEXT TO THE BOOK");
            try {
                shelter.adopt("Bella", true);
            } catch (Shelter.PowerCut e) {
                story.say("the power fails halfway: adoptions " + shelter.adoptions() + ", letters in the tray "
                        + shelter.waitingLetters().size());
            }
            shelter.adopt("Bella", false);
            story.say("once more: adoptions " + shelter.adoptions() + ", letters in the tray "
                    + shelter.waitingLetters().size());

            story.moment("THE COURIER COMES");
            shelter.adopt("Rocky", false);
            shelter.adopt("Luna", false);
            story.say("letters carried: " + courier.round());
            vet.appointments().forEach(text -> story.say("the vet reads: " + text));
            story.say("the next round carries: " + courier.round());

            story.moment("THE COURIER FALLS");
            shelter.adopt("Oscar", false);
            courier.round(1);
            story.say("Oscar's letter is delivered, and the courier falls before ticking it off");
            courier.round();
            story.say("the next round carries it again, Oscar's appointments: "
                    + vet.appointments().stream().filter(text -> text.startsWith("Oscar")).count() + "  <- TWICE");
        }

        try (Shelter shelter = new Shelter("numbers")) {
            Vet vet = new Vet(true);
            Courier courier = new Courier(shelter, vet);

            story.moment("THE VET CHECKS THE NUMBER");
            shelter.adopt("Oscar", false);
            courier.round(1);
            courier.round();
            story.say("letters that arrived: " + vet.letters() + ", appointments: " + vet.appointments().size());

            story.moment("KEEPING THE TRAY SMALL");
            for (int i = 1; i <= 50; i++) {
                shelter.adopt("Kitten " + i, false);
            }
            courier.round();
            shelter.adopt("Coco", false);
            story.say("letters thrown away because they were ticked: " + shelter.tidyUp());
            story.say("letters still waiting: " + shelter.waitingLetters().size());
        }
        return story.text();
    }
}
