package com.jk.explore.infra.consistenthashing;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HashMap;
import java.util.Map;
import java.util.TreeMap;

/** The ring. Trucks and guests both get a place on the path round the lake, and a guest walks on to the next truck. */
final class Lake {

    private static final int STEPS = 360_000;

    private final TreeMap<Integer, String> flags = new TreeMap<>();
    private final Map<String, Integer> flagsOfTruck = new HashMap<>();

    /** A truck may put up many flags, all with its name on them. More flags, more guests. */
    void add(String truck, int count) {
        flagsOfTruck.put(truck, count);
        for (int i = 0; i < count; i++) {
            flags.putIfAbsent(place(truck + "#" + i), truck);
        }
    }

    void remove(String truck) {
        flagsOfTruck.remove(truck);
        flags.values().removeIf(truck::equals);
    }

    /** The next flag along the path. After the last one, the path begins again. */
    String truckFor(String guest) {
        Map.Entry<Integer, String> next = flags.ceilingEntry(place(guest));
        return (next == null ? flags.firstEntry() : next).getValue();
    }

    int flags() {
        return flags.size();
    }

    /** The same name always gets the same place. */
    static int place(String name) {
        try {
            byte[] hash = MessageDigest.getInstance("SHA-256").digest(name.getBytes(StandardCharsets.UTF_8));
            long number = 0;
            for (int i = 0; i < 6; i++) {
                number = number << 8 | hash[i] & 0xff;
            }
            return (int) (number % STEPS);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }
}
