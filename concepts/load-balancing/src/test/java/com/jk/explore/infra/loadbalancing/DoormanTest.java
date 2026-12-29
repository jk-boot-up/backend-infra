package com.jk.explore.infra.loadbalancing;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Random;
import org.junit.jupiter.api.Test;

class DoormanTest {

    private final Counter fast = new Counter("fast", 2);
    private final Counter slow = new Counter("slow", 1);

    @Test
    void theShortestLineWins() {
        fast.join(5);
        assertEquals(slow, Doorman.shortestLine().choose(List.of(fast, slow)));
    }

    @Test
    void aFastClerkGetsTwiceAsManyVisitors() {
        Doorman doorman = Doorman.takingTurnsBySpeed();
        for (int i = 0; i < 9; i++) {
            doorman.choose(List.of(fast, slow)).join(1);
        }
        assertEquals(6, fast.served());
        assertEquals(3, slow.served());
    }

    @Test
    void nobodyIsSentToAClosedCounter() {
        fast.close();
        Doorman doorman = Doorman.onlyOpen(Doorman.takingTurns());
        for (int i = 0; i < 4; i++) {
            assertEquals(slow, doorman.choose(List.of(fast, slow)));
        }
    }

    @Test
    void waitingDependsOnTheWorkInFrontAndOnTheSpeed() {
        fast.join(4);
        assertEquals(2, fast.join(1));
    }

    @Test
    void twoChoicesAreBetterThanAllRunningToTheSamePlace() {
        assertTrue(ManyDoors.theBetterOfTwo(new Random(3)) < ManyDoors.everybodyToTheShortest());
    }
}
