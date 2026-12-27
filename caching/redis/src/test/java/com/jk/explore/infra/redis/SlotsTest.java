package com.jk.explore.infra.redis;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import redis.clients.jedis.util.JedisClusterCRC16;

/** The hand-written slot sum must agree with the published check value and with the client library. */
class SlotsTest {

    @Test
    void checksumMatchesThePublishedCheckValue() {
        assertEquals(0x31C3, Slots.checksum("123456789"));       // from the Redis Cluster specification
    }

    @ParameterizedTest
    @ValueSource(strings = {"price:kettle", "price:mug", "basket:{ana}", "{}", "a{b}c{d}", "{ana", "", "caf\u00e9"})
    void slotMatchesTheClientLibrary(String key) {
        assertEquals(JedisClusterCRC16.getSlot(key), Slots.of(key));
    }

    @Test
    void sameBracesMeanTheSameSlot() {
        assertEquals(Slots.of("basket:{ana}"), Slots.of("recent:{ana}"));
        assertTrue(Slots.of("basket:{ana}") != Slots.of("basket:{ben}"));
    }
}
