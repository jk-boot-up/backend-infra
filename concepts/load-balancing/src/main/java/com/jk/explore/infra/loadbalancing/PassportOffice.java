package com.jk.explore.infra.loadbalancing;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/** A passport office with several counters, and a doorman who decides where everybody goes. */
public final class PassportOffice {

    private PassportOffice() {
    }

    public static void main(String[] args) {
        System.out.print(run());
    }

    public static String run() {
        Story story = new Story();

        story.moment("ONE AFTER THE OTHER");
        List<Counter> calm = counters(1, 1, 1);
        int wait = day(calm, Doorman.takingTurns(), 3, 3, 3);
        story.say("served: " + served(calm) + ", longest wait: " + minutes(wait));

        story.moment("SOME VISITORS TAKE LONGER");
        List<Counter> blind = counters(1, 1, 1);
        wait = day(blind, Doorman.takingTurns(), 1, 1, 7);
        story.say("taking turns:      served " + served(blind) + ", longest wait: " + minutes(wait));
        List<Counter> seeing = counters(1, 1, 1);
        wait = day(seeing, Doorman.shortestLine(), 1, 1, 7);
        story.say("the shortest line: served " + served(seeing) + ", longest wait: " + minutes(wait));

        story.moment("A FASTER CLERK");
        List<Counter> equal = counters(2, 1);
        wait = day(equal, Doorman.takingTurns(), 3);
        story.say("the same number for everybody: served " + served(equal) + ", longest wait: " + minutes(wait));
        List<Counter> fair = counters(2, 1);
        wait = day(fair, Doorman.takingTurnsBySpeed(), 3);
        story.say("two turns for the fast clerk:  served " + served(fair) + ", longest wait: " + minutes(wait));

        story.moment("A CLERK GOES HOME");
        List<Counter> unnoticed = counters(1, 1, 1);
        unnoticed.get(1).close();
        day(unnoticed, Doorman.takingTurns(), 2);
        story.say("nobody looks: " + unnoticed.get(1).served() + " of 30 stand at a closed counter");
        List<Counter> noticed = counters(1, 1, 1);
        noticed.get(1).close();
        day(noticed, Doorman.onlyOpen(Doorman.takingTurns()), 2);
        story.say("the doorman looks: served " + served(noticed));

        story.moment("BACK TO THE SAME CLERK");
        List<Counter> three = counters(1, 1, 1);
        String monday = Doorman.sameAsLastTime("Mrs Rossi", three).name();
        story.say("Mrs Rossi comes twice, the same clerk has her papers: "
                + monday.equals(Doorman.sameAsLastTime("Mrs Rossi", three).name()));
        List<Counter> without = three.stream().filter(counter -> !counter.name().equals(monday)).toList();
        story.say("her clerk is ill, the next one has her papers: "
                + monday.equals(Doorman.sameAsLastTime("Mrs Rossi", without).name()));

        story.moment("MANY DOORS, ONE OLD BOARD");
        story.say("30 people come in at once, and the board is a minute old");
        story.say("everybody to the shortest line on the board: " + ManyDoors.everybodyToTheShortest() + " run to the same counter");
        story.say("the better one of two picked by chance: at most " + ManyDoors.theBetterOfTwo(new Random(11)) + " at the same counter");
        return story.text();
    }

    /** Thirty visitors, one every minute. Returns the longest time that anybody waited. */
    static int day(List<Counter> counters, Doorman doorman, int... minutes) {
        int longest = 0;
        for (int i = 0; i < 30; i++) {
            Counter counter = doorman.choose(counters);
            int wait = counter.join(minutes[i % minutes.length]);
            longest = Math.max(longest, wait);
            counters.stream().filter(Counter::isOpen).forEach(Counter::workOneMinute);
        }
        return longest;
    }

    private static List<Counter> counters(int... speeds) {
        List<Counter> all = new ArrayList<>();
        for (int speed : speeds) {
            all.add(new Counter(String.valueOf((char) ('A' + all.size())), speed));
        }
        return all;
    }

    private static String minutes(int number) {
        return number + (number == 1 ? " minute" : " minutes");
    }

    private static String served(List<Counter> counters) {
        return String.join(", ", counters.stream().map(counter -> counter.name() + " " + counter.served()).toList());
    }
}
