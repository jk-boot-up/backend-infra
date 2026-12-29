package com.jk.explore.infra.sharding;

import java.util.ArrayList;
import java.util.List;

/** A town that outgrows its post office, and has to divide its families over several. */
public final class TownPost {

    private static final int ROOM = 400;
    private static final int OFFICES = 4;

    private TownPost() {
    }

    public static void main(String[] args) {
        System.out.print(run());
    }

    public static String run() {
        Story story = new Story();
        List<String> families = families(1200);

        story.moment("ONE OFFICE IS TOO SMALL");
        PostOffice only = new PostOffice(ROOM);
        long sentAway = families.stream().filter(family -> !only.store(family, 1)).count();
        story.say("room for " + ROOM + " families, " + families.size() + " want to come");
        story.say("sent away: " + sentAway);

        story.moment("DIVIDED BY THE ALPHABET");
        Town alphabet = new Town(OFFICES, ROOM, Rule.byFirstLetter());
        sentAway = families.stream().filter(family -> !alphabet.store(family, 1)).count();
        story.say("A-F, G-L, M-R, S-Z: " + alphabet.familiesPerOffice() + " families");
        story.say("sent away: " + sentAway + ", because so many names here begin with M");

        story.moment("DIVIDED BY A MIXED-UP NUMBER");
        Town mixed = new Town(OFFICES, ROOM, Rule.byHash(OFFICES));
        sentAway = families.stream().filter(family -> !mixed.store(family, 1)).count();
        story.say("the four offices: " + mixed.familiesPerOffice() + " families");
        story.say("sent away: " + sentAway);

        story.moment("WHERE IS MY PARCEL");
        String someone = "Miller-7";
        story.say("the rule says: " + someone + " belongs to office " + (mixed.officeOf(someone) + 1));
        story.say("parcels there: " + mixed.parcelsOf(someone) + ", offices asked: 1");

        story.moment("A QUESTION ABOUT EVERYBODY");
        List<Integer> answers = mixed.askEveryOffice();
        story.say("how many parcels are in town? the offices say " + answers);
        story.say("added up: " + answers.stream().mapToInt(Integer::intValue).sum()
                + ", offices asked: " + answers.size());

        story.moment("THE FAMOUS FAMILY");
        Town famous = new Town(OFFICES, ROOM, Rule.byHash(OFFICES));
        for (int parcel = 0; parcel < 8000; parcel++) {
            famous.store("Starr", 1);
        }
        story.say("8000 parcels for one family, visits per office: " + famous.visitsPerOffice());
        Town spread = new Town(OFFICES, ROOM, Rule.byHash(OFFICES));
        for (int parcel = 0; parcel < 8000; parcel++) {
            spread.store("Starr/" + parcel % 16, 1);
        }
        story.say("with 16 boxes for that family:            " + spread.visitsPerOffice());

        story.moment("A FIFTH OFFICE OPENS");
        Rule four = Rule.byHash(4);
        Rule five = Rule.byHash(5);
        long moved = families.stream().filter(family -> four.officeOf(family) != five.officeOf(family)).count();
        story.say("dividing by 5 instead of 4: " + percent(moved, families.size()) + " of the families must move");
        DrawerPlan plan = new DrawerPlan(1000, 4);
        List<Integer> before = families.stream().map(plan::officeOf).toList();
        int drawers = plan.addOffice(4);
        moved = 0;
        for (int i = 0; i < families.size(); i++) {
            if (before.get(i) != plan.officeOf(families.get(i))) {
                moved++;
            }
        }
        story.say("with 1000 drawers, " + drawers + " drawers change office: "
                + percent(moved, families.size()) + " of the families move");

        story.moment("TWO PARCELS, ONE NUMBER");
        Numbers north = new Numbers("");
        Numbers south = new Numbers("");
        story.say("north office: parcel " + north.next() + ", south office: parcel " + south.next()
                + "  <- WHICH ONE IS IT?");
        story.say("with the office in front: " + new Numbers("north-").next() + " and "
                + new Numbers("south-").next());
        return story.text();
    }

    private static String percent(long part, int whole) {
        return Math.round(100.0 * part / whole) + "%";
    }

    /** Names as they are in real life: some first letters are much more common than others. */
    static List<String> families(int count) {
        String[] names = {"Adams", "Miller", "Moore", "Smith", "Martin", "Baker", "Morgan", "Hill", "Murphy", "Reed",
            "Mason", "Young"};
        List<String> families = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            families.add(names[i % names.length] + "-" + i / names.length);
        }
        return families;
    }
}
