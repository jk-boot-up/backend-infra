package com.jk.explore.infra.loadbalancing;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/** Stands at the entrance and says which counter to go to. */
interface Doorman {

    Counter choose(List<Counter> counters);

    /** One after the other, without looking. */
    static Doorman takingTurns() {
        int[] next = {0};
        return counters -> counters.get(next[0]++ % counters.size());
    }

    /** One after the other, but a fast clerk gets a turn more often. */
    static Doorman takingTurnsBySpeed() {
        int[] next = {0};
        return counters -> {
            List<Counter> turns = new ArrayList<>();
            counters.forEach(counter -> {
                for (int i = 0; i < counter.speed(); i++) {
                    turns.add(counter);
                }
            });
            return turns.get(next[0]++ % turns.size());
        };
    }

    /** Wherever the fewest people are standing right now. */
    static Doorman shortestLine() {
        return counters -> counters.stream().min(Comparator.comparingInt(Counter::people)).orElseThrow();
    }

    /** Only counters that are open; the other doorman decides between them. */
    static Doorman onlyOpen(Doorman other) {
        return counters -> other.choose(counters.stream().filter(Counter::isOpen).toList());
    }

    /** The same visitor always gets the same counter, worked out from the name. */
    static Counter sameAsLastTime(String visitor, List<Counter> counters) {
        return counters.get(Math.floorMod(visitor.hashCode(), counters.size()));
    }
}
