package com.jk.explore.infra.leaderelection;

import java.util.Random;

/** Five climbers of a mountain rescue team. One of them has to lead, and never two. */
public final class MountainRescue {

    private static final String[] NAMES = {"Ali", "Bea", "Cem", "Dora", "Emil"};

    private MountainRescue() {
    }

    public static void main(String[] args) {
        System.out.print(run());
    }

    public static String run() {
        Story story = new Story();

        story.moment("NO GUIDE YET");
        Team team = new Team(NAMES);
        int votes = new Team(NAMES).askForVotes("Bea");
        team.elect("Bea");
        story.say("Bea raises her hand: " + votes + " of 5 votes, needed: " + team.needed() + ", the guide is " + team.guides());

        story.moment("THE GUIDE IS SILENT");
        team.onlyTogether("Ali", "Cem", "Dora", "Emil");
        story.say("nobody hears Bea any more, Dora is the first who has waited long enough: " + team.elect("Dora"));
        story.say("this was round " + team.get("Dora").round());

        story.moment("TWO HANDS AT ONCE");
        Team four = new Team(NAMES);
        four.onlyTogether("Ali", "Bea", "Cem", "Dora");
        int[] both = four.bothAtOnce("Ali", "Cem", "Bea", "Dora");
        story.say("Emil is asleep, Ali gets " + both[0] + " votes, Cem gets " + both[1] + ", needed: " + four.needed() + ", so nobody leads");
        Random dice = new Random(4);
        int ali = dice.nextInt(1, 10);
        int cem = dice.nextInt(1, 10);
        story.say("both wait, each for as long as a dice says: Ali " + ali + " seconds, Cem " + cem + " seconds");
        String faster = ali < cem ? "Ali" : "Cem";
        story.say(faster + " asks again first and wins: " + four.elect(faster));

        story.moment("THE BRIDGE BREAKS");
        Team split = new Team(NAMES);
        split.elect("Ali");
        split.onlyTogether("Cem", "Dora", "Emil");
        story.say("Ali and Bea are on one side, three are on the other side");
        story.say("the three elect Cem: " + split.elect("Cem"));
        story.say("Bea tries it too, with only Ali there: " + split.elect("Bea"));

        story.moment("THE OLD GUIDE COMES BACK");
        Team back = new Team(NAMES);
        back.elect("Ali");
        back.onlyTogether("Bea", "Cem", "Dora", "Emil");
        back.elect("Cem");
        story.say("Ali heard nothing of it, so for a moment two think they lead: " + back.guides());
        back.everybodyTogether();
        back.speak("Ali");
        story.say("Ali says 'follow me' for round 1, the others already know round " + back.get("Cem").round() + ": " + back.guides());

        story.moment("WHY FIVE AND NOT FOUR");
        for (int size = 3; size <= 6; size++) {
            int needed = size / 2 + 1;
            story.say(size + " climbers: " + needed + " votes needed, " + (size - needed) + " may be missing");
        }
        return story.text();
    }
}
