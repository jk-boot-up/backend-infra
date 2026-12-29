package com.jk.explore.infra.toxiproxy;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Duration;
import java.util.List;
import org.junit.jupiter.api.Test;

class RadioTest {

    @Test
    void theOldestReportGoesFirst() throws Exception {
        try (Home home = new Home(true)) {
            Radio radio = new Radio("http://127.0.0.1:" + home.port(), Duration.ofSeconds(5));
            radio.sendOrKeep("one");
            radio.sendOrKeep("two");
            assertEquals(List.of("one", "two"), home.arrived());
            assertEquals(0, radio.waiting());
        }
    }

    @Test
    void whatDoesNotGetThroughIsKept() throws Exception {
        int nobodyThere;
        try (Home home = new Home(true)) {
            nobodyThere = home.port();
        }
        Radio radio = new Radio("http://127.0.0.1:" + nobodyThere, Duration.ofSeconds(1));
        radio.sendOrKeep("one");
        assertEquals(1, radio.waiting());
    }

    @Test
    void aCarefulHomeWritesDownNothingTwice() throws Exception {
        try (Home home = new Home(true)) {
            Radio radio = new Radio("http://127.0.0.1:" + home.port(), Duration.ofSeconds(5));
            assertTrue(radio.send("one") && radio.send("one"));
            assertEquals(1, home.arrived().size());
        }
    }
}
