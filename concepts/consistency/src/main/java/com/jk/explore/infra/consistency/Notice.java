package com.jk.explore.infra.consistency;

/** Something written on a board, and when it was written. */
record Notice(String text, int time) {

    /** Keeps the later one. The other one is lost. */
    static Notice later(Notice one, Notice other) {
        return other.time() > one.time() ? other : one;
    }
}
