package com.jk.explore.infra.redis;

import java.nio.charset.StandardCharsets;

/** Works out, by hand, which of a cluster's 16384 slots a key belongs to. */
public final class Slots {

    static final int COUNT = 16384;

    private Slots() {
    }

    public static int of(String key) {
        return checksum(hashedPart(key)) % COUNT;
    }

    /** Only the text inside the first {braces} counts, when there is any. */
    static String hashedPart(String key) {
        int open = key.indexOf('{');
        int close = key.indexOf('}', open + 1);
        return open >= 0 && close > open + 1 ? key.substring(open + 1, close) : key;
    }

    /** CRC16, the checksum Redis Cluster uses: every letter changes the number. */
    static int checksum(String text) {
        int crc = 0;
        for (byte b : text.getBytes(StandardCharsets.UTF_8)) {
            crc ^= (b & 0xff) << 8;
            for (int bit = 0; bit < 8; bit++) {
                crc = (crc & 0x8000) != 0 ? (crc << 1) ^ 0x1021 : crc << 1;
            }
            crc &= 0xffff;
        }
        return crc;
    }
}
