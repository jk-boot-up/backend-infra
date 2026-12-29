package com.jk.explore.infra.leaderelection;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.junit.jupiter.api.Test;

class TeamTest {

    private final Team team = new Team("A", "B", "C", "D", "E");

    @Test
    void aSmallGroupCannotElectAnybody() {
        team.onlyTogether("A", "B");
        assertFalse(team.elect("A"));
        assertTrue(team.elect("C"));
        assertEquals(List.of("C"), team.guides());
    }

    @Test
    void oneVoteInEachRound() {
        Climber climber = new Climber("A");
        assertTrue(climber.vote("B", 1));
        assertFalse(climber.vote("C", 1));
        assertTrue(climber.vote("B", 1));
        assertTrue(climber.vote("C", 2));
    }

    @Test
    void twoGuidesNeverBelongToTheSameRound() {
        team.elect("A");
        team.onlyTogether("C", "D", "E");
        team.elect("D");
        assertEquals(List.of("A", "D"), team.guides());
        assertTrue(team.get("A").round() < team.get("D").round());
    }
}
