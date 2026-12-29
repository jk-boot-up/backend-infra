package com.jk.explore.infra.eventsourcing;

/** Something that happened in the club. It is never changed and never removed. */
sealed interface Event {

    record Joined(String player) implements Event {
    }

    record Won(String winner, String loser) implements Event {
    }

    /** The result with this place in the notebook was a mistake. The mistake stays, and so does this note. */
    record Corrected(int place) implements Event {
    }
}
