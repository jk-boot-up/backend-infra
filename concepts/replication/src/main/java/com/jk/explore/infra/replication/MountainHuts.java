package com.jk.explore.infra.replication;

import java.util.List;

/** Three mountain huts keep the same weather book, so that hikers can read it even when one hut is snowed in. */
public final class MountainHuts {

    private MountainHuts() {
    }

    public static void main(String[] args) {
        System.out.print(run());
    }

    public static String run() {
        Story story = new Story();

        story.moment("ONE BOOK, ONE HUT");
        Hut alone = new Hut("Eagle");
        alone.write(new Hut.Line(1, "sunny"));
        alone.snowedIn();
        story.say("Eagle hut is snowed in, hikers who can read the book: " + (alone.isOpen() ? "all" : "none"));

        story.moment("THREE BOOKS");
        Hut eagle = new Hut("Eagle");
        Hut marmot = new Hut("Marmot");
        Hut fox = new Hut("Fox");
        List<Hut> huts = List.of(eagle, marmot, fox);
        Leader leader = new Leader(eagle, List.of(marmot, fox), 1);
        leader.writeAndCopyLater("sunny");
        leader.copyToTheOthers();
        story.say("Eagle writes, the others copy: " + books(huts));
        story.say("huts where hikers can read: " + huts.stream().filter(Hut::isOpen).count());

        story.moment("A COPY THAT IS LATE");
        leader.writeAndCopyLater("storm");
        story.say("Eagle has just written: " + eagle.newest());
        story.say("a hiker reads at Fox: " + fox.newest() + "  <- OLD NEWS");
        leader.copyToTheOthers();
        story.say("a moment later at Fox: " + fox.newest());

        story.moment("LOST WITH THE LEADER");
        leader.writeAndCopyLater("avalanche danger");
        story.say("Eagle says \"written down\", and is snowed in before anybody copies");
        eagle.snowedIn();
        Leader second = Leader.elect(huts, 2);
        story.say(second.hut().name() + " takes over, newest line: " + second.hut().newest()
                + "  <- THE WARNING IS GONE");

        story.moment("WAIT FOR A SECOND BOOK");
        boolean safe = second.writeAndWaitFor(2, "avalanche danger");
        story.say("Marmot writes, and waits until 2 of 3 books have it: " + (safe ? "done" : "not safe yet"));
        marmot.snowedIn();
        eagle.reachableAgain();
        eagle.copyFrom(fox);
        Leader third = Leader.elect(huts, 3);
        story.say("Marmot is snowed in too, " + third.hut().name() + " takes over, newest line: "
                + third.hut().newest());

        story.moment("NOT ENOUGH HUTS");
        fox.snowedIn();
        Leader eagleLeads = third.hut() == eagle ? third : new Leader(eagle, List.of(marmot, fox), 3);
        boolean accepted = eagleLeads.writeAndWaitFor(2, "path closed");
        story.say("only Eagle is left, it writes \"path closed\": " + (accepted ? "done" : "refused, 1 book is not enough"));

        story.moment("TWO LEADERS");
        Hut north = new Hut("North");
        Hut south = new Hut("South");
        Hut valley = new Hut("Valley");
        Leader old = new Leader(north, List.of(south, valley), 1);
        old.writeAndWaitFor(2, "fog");
        north.snowedIn();
        Leader fresh = Leader.elect(List.of(north, south, valley), 2);
        north.reachableAgain();
        story.say("North was cut off, " + fresh.hut().name() + " leads now. North comes back and still thinks it leads");
        story.say("North, leader number 1, writes \"clear sky\": "
                + (old.writeAndWaitFor(2, "clear sky") ? "done" : "refused, the others follow leader number 2"));
        fresh.writeAndWaitFor(2, "hail");
        fresh.copyToTheOthers();
        story.say("everybody copies from " + fresh.hut().name() + ": " + books(List.of(north, south, valley)));
        return story.text();
    }

    private static String books(List<Hut> huts) {
        return String.join(", ", huts.stream().map(hut -> hut.name() + " " + hut.newest()).toList());
    }
}
