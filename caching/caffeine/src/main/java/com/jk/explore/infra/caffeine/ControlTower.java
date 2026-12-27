package com.jk.explore.infra.caffeine;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

/** Knows every gate, but takes a phone call to ask. Counts the calls. */
final class ControlTower {

    private final Map<String, String> gates = new ConcurrentHashMap<>();
    private final AtomicInteger calls = new AtomicInteger();

    void assign(String flight, String gate) {
        gates.put(flight, gate);
    }

    /** One slow phone call. */
    String gateOf(String flight) {
        calls.incrementAndGet();
        try {
            Thread.sleep(20);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        return gates.get(flight);
    }

    int calls() {
        return calls.get();
    }
}
