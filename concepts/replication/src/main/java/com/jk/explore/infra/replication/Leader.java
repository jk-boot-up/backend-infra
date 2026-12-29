package com.jk.explore.infra.replication;

import java.util.Comparator;
import java.util.List;

/** All writing goes through one hut. The leader passes each line on to the others. */
final class Leader {

    private final Hut own;
    private final List<Hut> others;
    private final int term;

    Leader(Hut own, List<Hut> others, int term) {
        this.own = own;
        this.others = others;
        this.term = term;
    }

    /** Says "done" at once and copies later. Fast, but the newest line exists only here for a while. */
    boolean writeAndCopyLater(String text) {
        return own.write(new Hut.Line(term, text));
    }

    /** Says "done" only when enough huts, the leader included, have the line. */
    boolean writeAndWaitFor(int copies, String text) {
        Hut.Line line = new Hut.Line(term, text);
        int written = own.write(line) ? 1 : 0;
        for (Hut other : others) {
            if (other.write(line)) {
                written++;
            }
        }
        return written >= copies;
    }

    void copyToTheOthers() {
        others.forEach(other -> other.copyFrom(own));
    }

    Hut hut() {
        return own;
    }

    int term() {
        return term;
    }

    /** The open hut with the fullest book takes over, with a higher term. Most of the huts must be there to agree. */
    static Leader elect(List<Hut> huts, int newTerm) {
        List<Hut> open = huts.stream().filter(Hut::isOpen).toList();
        if (open.size() <= huts.size() / 2) {
            throw new IllegalStateException("only " + open.size() + " of " + huts.size() + " huts answer");
        }
        open.forEach(hut -> hut.promise(newTerm));
        Hut best = open.stream().max(Comparator.comparingInt(Hut::lines)).orElseThrow();
        return new Leader(best, huts.stream().filter(hut -> hut != best).toList(), newTerm);
    }
}
