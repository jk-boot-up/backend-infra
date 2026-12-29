package com.jk.explore.infra.deadletterqueues;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;

/** Takes one toy after the other from the line. Every attempt takes one minute. */
final class Hospital {

    /** What to do with a toy that cannot be repaired. */
    enum Rule { TRY_AT_ONCE_FOR_EVER, TRY_A_FEW_TIMES, LOOK_AT_THE_REASON }

    private record Waiting(Toy toy, int tries, int notBefore) {
    }

    /** A toy on the side table, with a note that says why it is there. */
    record OnTheSide(Toy toy, String reason, int tries) {
        @Override
        public String toString() {
            return toy.name() + " (" + reason + ", tries: " + tries + ")";
        }
    }

    private static final int MOST_TRIES = 4;

    private final Workbench bench;
    private final Rule rule;
    private final Deque<Waiting> line = new ArrayDeque<>();
    private final List<String> repaired = new ArrayList<>();
    private final List<OnTheSide> sideTable = new ArrayList<>();
    private int now;
    private int attempts;

    Hospital(Workbench bench, Rule rule) {
        this.bench = bench;
        this.rule = rule;
    }

    void send(Toy toy) {
        line.add(new Waiting(toy, 0, 0));
    }

    /** Works for some minutes, or until nothing is left. */
    void work(int minutes) {
        for (int end = now + minutes; now < end && !line.isEmpty(); now++) {
            Waiting next = nextOne();
            if (next != null) {
                attempt(next);
            }
        }
    }

    /** The first toy whose pause is over. */
    private Waiting nextOne() {
        for (Waiting waiting : line) {
            if (waiting.notBefore() <= now) {
                line.remove(waiting);
                return waiting;
            }
        }
        return null;
    }

    private void attempt(Waiting waiting) {
        attempts++;
        int tries = waiting.tries() + 1;
        try {
            bench.repair(waiting.toy(), now);
            repaired.add(waiting.toy().name());
        } catch (Workbench.Trouble trouble) {
            if (rule == Rule.TRY_AT_ONCE_FOR_EVER) {
                line.addFirst(new Waiting(waiting.toy(), tries, 0));
            } else if (tries == MOST_TRIES || rule == Rule.LOOK_AT_THE_REASON && !trouble.mayGoAway()) {
                sideTable.add(new OnTheSide(waiting.toy(), trouble.getMessage(), tries));
            } else {
                line.add(new Waiting(waiting.toy(), tries, now + pause(tries)));
            }
        }
    }

    /** Two minutes, then four, then eight: a longer pause after every failure. */
    static int pause(int tries) {
        return 1 << tries;
    }

    /** Somebody has solved the problem: the toy goes back into the line, and starts from the beginning. */
    void sendAgain(OnTheSide item, Toy better) {
        sideTable.remove(item);
        send(better);
    }

    List<String> repaired() {
        return repaired;
    }

    List<OnTheSide> sideTable() {
        return List.copyOf(sideTable);
    }

    int attempts() {
        return attempts;
    }
}
