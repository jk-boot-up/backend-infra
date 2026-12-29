package com.jk.explore.infra.eventsourcing;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.Map;
import org.junit.jupiter.api.Test;

class NotebookTest {

    private final Notebook notebook = new Notebook();
    private final Club club = new Club(notebook);

    private PointsBoard board() {
        PointsBoard board = new PointsBoard(notebook);
        board.catchUp();
        return board;
    }

    @Test
    void whatIsRefusedIsNotWrittenDown() {
        club.join("Ida");
        assertThrows(IllegalArgumentException.class, () -> club.won("Ida", "Nobody"));
        assertEquals(1, notebook.size());
    }

    @Test
    void catchingUpTwiceCountsNothingTwice() {
        club.join("Ida");
        club.join("Max");
        club.won("Ida", "Max");
        PointsBoard board = board();
        board.catchUp();
        assertEquals(Map.of("Ida", 1, "Max", 0), board.points());
    }

    @Test
    void aNewClubDeskKnowsTheMembersFromTheNotebook() {
        club.join("Ida");
        club.join("Max");
        new Club(notebook).won("Max", "Ida");
        assertEquals(1, board().points().get("Max"));
    }

    @Test
    void theNotebookCannotBeChangedFromOutside() {
        club.join("Ida");
        assertThrows(UnsupportedOperationException.class, () -> notebook.from(0).clear());
    }
}
