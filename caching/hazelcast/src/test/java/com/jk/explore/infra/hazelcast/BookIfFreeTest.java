package com.jk.explore.infra.hazelcast;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.AbstractMap.SimpleEntry;
import org.junit.jupiter.api.Test;

class BookIfFreeTest {

    @Test
    void booksAFreeTaxi() {
        var entry = new SimpleEntry<>("taxi 1", new Taxi("station", ""));
        assertTrue(new BookIfFree("Lena").process(entry));
        assertEquals("Lena", entry.getValue().customer());
    }

    @Test
    void leavesATakenTaxiAlone() {
        var entry = new SimpleEntry<>("taxi 1", new Taxi("station", "Lena"));
        assertFalse(new BookIfFree("Paul").process(entry));
        assertEquals("Lena", entry.getValue().customer());
    }
}
