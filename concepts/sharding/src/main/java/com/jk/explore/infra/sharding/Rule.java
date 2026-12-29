package com.jk.explore.infra.sharding;

import java.nio.charset.StandardCharsets;
import java.util.zip.CRC32;

/** Decides which post office a family belongs to. The family name is the shard key. */
@FunctionalInterface
interface Rule {

    int officeOf(String family);

    /** By range: A to F, G to L, M to R, S to Z. Neighbours in the alphabet stay together. */
    static Rule byFirstLetter() {
        return family -> {
            char letter = family.charAt(0);
            return letter <= 'F' ? 0 : letter <= 'L' ? 1 : letter <= 'R' ? 2 : 3;
        };
    }

    /** By hash, divided by the number of offices. Even, but it changes for nearly everybody when an office is added. */
    static Rule byHash(int offices) {
        return family -> (int) (mix(family) % offices);
    }

    /** Turns a name into a number that looks random, but is always the same for the same name. */
    static long mix(String family) {
        CRC32 crc = new CRC32();
        crc.update(family.getBytes(StandardCharsets.UTF_8));
        long mixed = crc.getValue() * 0x9E3779B97F4A7C15L;
        return (mixed ^ mixed >>> 32) & 0xFFFFFFFFL;
    }
}
