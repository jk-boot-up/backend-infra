package com.jk.explore.infra.eventsourcing;

import java.util.ArrayList;
import java.util.List;

/** The club's notebook. New lines are written at the end, and that is all one can do with it. */
final class Notebook {

    private final List<Event> lines = new ArrayList<>();

    /** Returns the place of the new line. */
    int write(Event event) {
        lines.add(event);
        return lines.size() - 1;
    }

    List<Event> from(int place) {
        return List.copyOf(lines.subList(place, lines.size()));
    }

    Event at(int place) {
        return lines.get(place);
    }

    int size() {
        return lines.size();
    }
}
