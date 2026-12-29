package com.jk.explore.infra.replication;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.junit.jupiter.api.Test;

class LeaderTest {

    private final Hut a = new Hut("A");
    private final Hut b = new Hut("B");
    private final Hut c = new Hut("C");
    private final Leader leader = new Leader(a, List.of(b, c), 1);

    @Test
    void aLineInTwoBooksSurvivesTheLossOfTheLeader() {
        c.snowedIn();
        assertTrue(leader.writeAndWaitFor(2, "x"));
        c.reachableAgain();
        a.snowedIn();
        assertEquals("x", Leader.elect(List.of(a, b, c), 2).hut().newest());
    }

    @Test
    void oneBookIsNotEnoughWhenTwoAreAskedFor() {
        b.snowedIn();
        c.snowedIn();
        assertFalse(leader.writeAndWaitFor(2, "x"));
    }

    @Test
    void noNewLeaderWithoutAMajority() {
        a.snowedIn();
        b.snowedIn();
        assertThrows(IllegalStateException.class, () -> Leader.elect(List.of(a, b, c), 2));
    }

    @Test
    void anOldLeaderIsRefused() {
        a.snowedIn();
        Leader.elect(List.of(a, b, c), 2);
        a.reachableAgain();
        assertFalse(leader.writeAndWaitFor(2, "x"));
    }
}
