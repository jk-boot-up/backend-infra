package com.jk.explore.infra.eventsourcing;

import java.util.HashSet;
import java.util.Set;

/** Checks what somebody wants to do. Only if it is allowed, it becomes a line in the notebook. */
final class Club {

    private final Notebook notebook;
    private final Set<String> members = new HashSet<>();

    Club(Notebook notebook) {
        this.notebook = notebook;
        for (Event event : notebook.from(0)) {
            if (event instanceof Event.Joined joined) {
                members.add(joined.player());
            }
        }
    }

    void join(String player) {
        if (members.add(player)) {
            notebook.write(new Event.Joined(player));
        }
    }

    int won(String winner, String loser) {
        if (!members.contains(winner) || !members.contains(loser) || winner.equals(loser)) {
            throw new IllegalArgumentException(winner + " against " + loser + ": both have to be members");
        }
        return notebook.write(new Event.Won(winner, loser));
    }

    void correct(int place) {
        notebook.write(new Event.Corrected(place));
    }
}
