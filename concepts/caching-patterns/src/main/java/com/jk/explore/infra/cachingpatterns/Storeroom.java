package com.jk.explore.infra.cachingpatterns;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

/** The database: always right, but far away. Counts every walk. */
final class Storeroom {

    private final Map<String, Integer> prices = new ConcurrentHashMap<>();
    private final AtomicInteger walks = new AtomicInteger();

    /** Returns null when there is no such toy. */
    Integer price(String toy) {
        walks.incrementAndGet();
        try {
            Thread.sleep(5);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        return prices.get(toy);
    }

    void setPrice(String toy, int price) {
        walks.incrementAndGet();
        prices.put(toy, price);
    }

    /** How many walks since the last time somebody asked. */
    int walks() {
        return walks.getAndSet(0);
    }
}
