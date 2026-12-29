package com.jk.explore.infra.rest;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class BoatServerTest {

    private static final String SWAN = "{\"name\":\"Swan\",\"seats\":4}";

    private BoatServer server;
    private Phone phone;

    @BeforeEach
    void open() throws Exception {
        server = new BoatServer();
        phone = new Phone(server.address());
    }

    @AfterEach
    void close() {
        phone.close();
        server.close();
    }

    @Test
    void aBrokenBodyIsTheCallersMistake() throws Exception {
        assertEquals(400, phone.send("POST", "/boats", "{oops").statusCode());
        assertEquals(400, phone.send("POST", "/boats", "{}").statusCode());
        assertEquals(400, phone.send("GET", "/boats/abc", null).statusCode());
    }

    @Test
    void aDeletedBoatIsGone() throws Exception {
        phone.send("POST", "/boats", SWAN);
        assertEquals(204, phone.send("DELETE", "/boats/1", null).statusCode());
        assertEquals(404, phone.send("GET", "/boats/1", null).statusCode());
    }

    @Test
    void anUnknownVersionGetsTheWholeBoat() throws Exception {
        phone.send("POST", "/boats", SWAN);
        assertEquals(200, phone.send("GET", "/boats/1", null, "If-None-Match", "\"v7\"").statusCode());
        assertEquals(304, phone.send("GET", "/boats/1", null, "If-None-Match", "\"v1\"").statusCode());
    }

    @Test
    void anEmptyListIsStillAList() throws Exception {
        assertEquals("[]", phone.send("GET", "/boats", null).body());
    }
}
