package com.jk.explore.infra.eventsourcing;

import java.util.Map;
import java.util.TreeMap;

/** A board for one question: who has how many points? It can always be made again from the notebook. */
final class PointsBoard {

    private final Notebook notebook;
    private final Map<String, Integer> points;
    private int readUpTo;
    private int linesRead;

    PointsBoard(Notebook notebook) {
        this(notebook, new Photo(new TreeMap<>(), 0));
    }

    /** Starts from a photo of an older board, so that only the lines after it have to be read. */
    PointsBoard(Notebook notebook, Photo photo) {
        this.notebook = notebook;
        this.points = new TreeMap<>(photo.points());
        this.readUpTo = photo.readUpTo();
    }

    /** Reads the lines that are new since the last time. */
    void catchUp() {
        for (Event event : notebook.from(readUpTo)) {
            apply(event);
            readUpTo++;
            linesRead++;
        }
    }

    private void apply(Event event) {
        switch (event) {
            case Event.Joined joined -> points.putIfAbsent(joined.player(), 0);
            case Event.Won won -> points.merge(won.winner(), 1, Integer::sum);
            case Event.Corrected corrected -> {
                if (notebook.at(corrected.place()) instanceof Event.Won won) {
                    points.merge(won.winner(), -1, Integer::sum);
                }
            }
        }
    }

    Map<String, Integer> points() {
        return points;
    }

    int linesRead() {
        return linesRead;
    }

    Photo photo() {
        return new Photo(Map.copyOf(points), readUpTo);
    }

    record Photo(Map<String, Integer> points, int readUpTo) {
    }
}
