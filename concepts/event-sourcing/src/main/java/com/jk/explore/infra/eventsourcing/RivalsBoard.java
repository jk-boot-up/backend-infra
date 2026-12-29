package com.jk.explore.infra.eventsourcing;

import java.util.Map;
import java.util.TreeMap;

/** Another board for another question: who has beaten whom, and how often? */
final class RivalsBoard {

    private final Map<String, Integer> wins = new TreeMap<>();

    RivalsBoard(Notebook notebook) {
        for (Event event : notebook.from(0)) {
            if (event instanceof Event.Won won) {
                count(won, 1);
            } else if (event instanceof Event.Corrected corrected && notebook.at(corrected.place()) instanceof Event.Won won) {
                count(won, -1);
            }
        }
    }

    private void count(Event.Won won, int howMany) {
        wins.merge(won.winner() + " beat " + won.loser(), howMany, Integer::sum);
    }

    Map<String, Integer> wins() {
        return wins;
    }
}
