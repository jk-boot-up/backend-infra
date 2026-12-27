package com.jk.explore.infra.redis;

import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import redis.clients.jedis.RedisClient;

/** One shopper's basket (a hash) and recently viewed products (a list). */
public final class Basket {

    private static final int RECENT_TO_KEEP = 3;

    private final RedisClient redis;
    private final String shopper;

    public Basket(RedisClient redis, String shopper) {
        this.redis = redis;
        this.shopper = shopper;
    }

    public long add(String product, int quantity) {
        return redis.hincrBy("basket:" + shopper, product, quantity);
    }

    /** The basket, sorted by product name. */
    public Map<String, String> contents() {
        return new TreeMap<>(redis.hgetAll("basket:" + shopper));
    }

    public void viewed(String product) {
        String key = "recent:" + shopper;
        redis.lpush(key, product);                    // newest at the front
        redis.ltrim(key, 0, RECENT_TO_KEEP - 1);      // keep only three
    }

    public List<String> recent() {
        return redis.lrange("recent:" + shopper, 0, -1);
    }
}
