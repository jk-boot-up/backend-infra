package com.jk.explore.infra.redis;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

/** Stands in for the shop's slow database, and counts every trip made to it. */
public final class Warehouse {

    private final Map<String, String> prices = new ConcurrentHashMap<>();
    private final AtomicInteger trips = new AtomicInteger();

    public Warehouse stock(String product, String price) {
        prices.put(product, price);
        return this;
    }

    public String price(String product) {
        trips.incrementAndGet();
        return prices.get(product);
    }

    public int trips() {
        return trips.get();
    }
}
