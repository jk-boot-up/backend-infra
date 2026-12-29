package com.jk.explore.infra.backpressure;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.jk.explore.infra.backpressure.Orchard.WhenFull;
import org.junit.jupiter.api.Test;

class OrchardTest {

    @Test
    void thePileNeverGrowsBeyondItsLimit() {
        for (WhenFull rule : WhenFull.values()) {
            assertEquals(10, new Orchard(10, rule).work(100).highest());
        }
    }

    @Test
    void noBasketGoesMissing() {
        Orchard orchard = new Orchard(10, WhenFull.OLDEST_IS_THROWN_AWAY).work(100);
        int left = 500 - orchard.pressed() - orchard.thrownAway();
        assertTrue(left >= 0 && left <= 10);
    }

    @Test
    void thePressGetsNeverMoreThanItAskedFor() throws Exception {
        AskedPickers pickers = new AskedPickers();
        AskingPress press = new AskingPress(4, 10);
        pickers.subscribe(press);
        assertEquals(10, press.received().size());
        assertEquals(10, pickers.picked());
        assertEquals(12, press.asked());
    }
}
