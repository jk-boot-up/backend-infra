package com.jk.explore.infra.consistency;

/** One choir, two villages, a notice board in each of them, and a road that is sometimes full of snow. */
public final class TwoVillages {

    private TwoVillages() {
    }

    public static void main(String[] args) {
        System.out.print(run());
    }

    public static String run() {
        Story story = new Story();

        story.moment("ONE CHOIR, TWO BOARDS");
        Board hill = new Board();
        Board valley = new Board();
        Road road = new Road(hill, valley);
        road.writeOnBoth(new Notice("8 o'clock", 1));
        story.say(boards(hill, valley));

        story.moment("BETTER NO ANSWER");
        road.snowedIn();
        story.say("the road is full of snow, the hill wants 9 o'clock on both boards: " + road.writeOnBoth(new Notice("9 o'clock", 2)));
        story.say(boards(hill, valley) + ", they still agree");

        story.moment("BETTER AN OLD ANSWER");
        road.writeHere(hill, new Notice("9 o'clock", 3));
        story.say("the hill writes it on its own board: " + boards(hill, valley));
        story.say("everybody gets an answer, but not everybody gets the same one");

        story.moment("THE SNOW MELTS");
        road.writeHere(valley, new Notice("6 o'clock", 4));
        hill.join("Ana");
        valley.join("Ben");
        story.say("meanwhile the valley wrote something too: " + boards(hill, valley));
        road.openAgain();
        story.say("the later notice wins: " + boards(hill, valley) + ", the wish of the hill is lost");
        story.say("the list of singers is put together: " + hill.singers());

        story.moment("READ WHAT YOU WROTE");
        road.snowedIn();
        road.writeHere(hill, new Notice("5 o'clock", 5));
        story.say("Nina writes 5 o'clock on the hill, walks down, and reads: " + valley.read().text());
        story.say("she says 'I have seen notice 5 already': " + valley.readAtLeast(5));

        story.moment("ASK MORE THAN HALF");
        story.say("three boards, write on 2, ask 1: the newest notice is missed in " + Majority.missed(3, 2, 1) + " of 9 cases");
        story.say("three boards, write on 2, ask 2: the newest notice is missed in " + Majority.missed(3, 2, 2) + " of 9 cases");
        return story.text();
    }

    private static String boards(Board hill, Board valley) {
        return "hill " + hill.read().text() + ", valley " + valley.read().text();
    }
}
