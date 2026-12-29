package com.jk.explore.infra.backpressure;

import java.util.ArrayDeque;
import java.util.Deque;

/** Pickers, a pile of baskets, and a press, minute by minute. The pickers are faster than the press. */
final class Orchard {

    static final int PICKED = 5;
    static final int PRESSED = 3;
    static final int NO_LIMIT = Integer.MAX_VALUE;

    /** What happens to a basket when the pile is full. */
    enum WhenFull { PICKERS_WAIT, OLDEST_IS_THROWN_AWAY }

    private final int limit;
    private final WhenFull whenFull;
    private final Deque<Integer> pile = new ArrayDeque<>();
    private int highest;
    private int longestWait;
    private int thrownAway;
    private int pressed;
    private int notPicked;

    Orchard(int limit, WhenFull whenFull) {
        this.limit = limit;
        this.whenFull = whenFull;
    }

    Orchard work(int minutes) {
        for (int now = 0; now < minutes; now++) {
            for (int i = 0; i < PICKED; i++) {
                pick(now);
            }
            highest = Math.max(highest, pile.size());
            for (int i = 0; i < PRESSED && !pile.isEmpty(); i++) {
                longestWait = Math.max(longestWait, now - pile.poll());
                pressed++;
            }
        }
        return this;
    }

    private void pick(int now) {
        if (pile.size() >= limit) {
            if (whenFull == WhenFull.PICKERS_WAIT) {
                notPicked++;
                return;
            }
            pile.poll();
            thrownAway++;
        }
        pile.add(now);
    }

    int highest() {
        return highest;
    }

    int longestWait() {
        return longestWait;
    }

    int thrownAway() {
        return thrownAway;
    }

    int pressed() {
        return pressed;
    }

    /** Baskets that stay on the tree for now, because the pickers had to pause. */
    int notPicked() {
        return notPicked;
    }
}
