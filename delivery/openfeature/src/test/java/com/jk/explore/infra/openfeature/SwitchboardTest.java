package com.jk.explore.infra.openfeature;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.stream.IntStream;
import org.junit.jupiter.api.Test;

class SwitchboardTest {

    @Test
    void guestsAreSpreadEvenly() {
        for (int percent : new int[] {5, 20, 80}) {
            long in = IntStream.range(0, 100_000).filter(i -> Switchboard.place("visitor-" + i) < percent).count();
            assertTrue(Math.abs(in - percent * 1000L) < 1500, percent + " percent gave " + in);
        }
    }

    @Test
    void everyPlaceIsBetween0And99() {
        assertTrue(IntStream.range(0, 100_000).map(i -> Switchboard.place("x" + i)).allMatch(place -> place >= 0 && place < 100));
    }
}
