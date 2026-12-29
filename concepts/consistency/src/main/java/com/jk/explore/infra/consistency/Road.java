package com.jk.explore.infra.consistency;

/** The road between two boards. When there is too much snow, nothing gets through. */
final class Road {

    private final Board hill;
    private final Board valley;
    private boolean open = true;

    Road(Board hill, Board valley) {
        this.hill = hill;
        this.valley = valley;
    }

    void snowedIn() {
        open = false;
    }

    /** Careful: a change counts only if it can be written on both boards. */
    boolean writeOnBoth(Notice notice) {
        if (!open) {
            return false;
        }
        hill.write(notice);
        valley.write(notice);
        return true;
    }

    /** Quick: write it here, and tell the other board as soon as the road allows it. */
    void writeHere(Board here, Notice notice) {
        here.write(notice);
        if (open) {
            hill.meet(valley);
        }
    }

    void openAgain() {
        open = true;
        hill.meet(valley);
    }
}
