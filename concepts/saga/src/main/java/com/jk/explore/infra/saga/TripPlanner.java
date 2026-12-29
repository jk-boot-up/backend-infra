package com.jk.explore.infra.saga;

import java.util.ArrayList;
import java.util.List;

/** Books one company after the other. When one says no, it cancels the earlier ones, the last one first. */
final class TripPlanner {

    static final int NEVER = -1;

    private final List<Booking> steps;
    private final int people;
    private final List<String> diary;

    /** The diary survives the planner: another planner can continue from it. */
    TripPlanner(List<Booking> steps, int people, List<String> diary) {
        this.steps = steps;
        this.people = people;
        this.diary = diary;
    }

    /** Returns true when the whole trip is booked. Stops in the middle after the given number of steps, if asked to. */
    boolean plan(int fallsIllAfter) {
        int done = 0;
        for (Booking step : steps) {
            if (diary.contains("booked " + step.name())) {
                continue;
            }
            if (!step.book(people)) {
                diary.add("no room at " + step.name());
                undo();
                return false;
            }
            diary.add("booked " + step.name());
            if (++done == fallsIllAfter) {
                return false;
            }
        }
        diary.add("trip is on");
        return true;
    }

    /** Continues wherever the diary ends: forwards, or backwards when a company has already said no. */
    boolean carryOn() {
        if (diary.stream().anyMatch(line -> line.startsWith("no room"))) {
            undo();
            return false;
        }
        return plan(NEVER);
    }

    private void undo() {
        for (Booking step : steps.reversed()) {
            if (diary.contains("booked " + step.name()) && !diary.contains("cancelled " + step.name())) {
                while (!step.cancel(people)) {
                    diary.add("nobody answers at " + step.name() + ", try again");
                }
                diary.add("cancelled " + step.name());
            }
        }
        diary.add("trip is off");
    }

    static List<String> newDiary() {
        return new ArrayList<>();
    }
}
