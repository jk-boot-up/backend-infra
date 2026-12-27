package com.jk.explore.infra.redis;

import java.util.List;
import java.util.UUID;
import redis.clients.jedis.RedisClient;
import redis.clients.jedis.params.SetParams;

/** A product page where only one shopper's request may refill a missing price. */
public final class GuardedPage {

    private static final int LOCK_MILLIS = 10_000;
    private static final String UNLOCK = """
            if redis.call('GET', KEYS[1]) == ARGV[1] then return redis.call('DEL', KEYS[1]) end
            return 0
            """;

    private final RedisClient redis;
    private final Warehouse database;

    public GuardedPage(RedisClient redis, Warehouse database) {
        this.redis = redis;
        this.database = database;
    }

    public String price(String product) throws InterruptedException {
        String key = "price:" + product;
        String lock = "lock:" + product;
        String me = UUID.randomUUID().toString();
        while (true) {
            String price = redis.get(key);
            if (price != null) {
                return price;
            }
            String won = redis.set(lock, me, SetParams.setParams().nx().px(LOCK_MILLIS));
            if (won != null) {
                try {
                    return refill(key, product);
                } finally {
                    redis.eval(UNLOCK, List.of(lock), List.of(me));   // only my own lock
                }
            }
            Thread.sleep(20);                  // someone else is fetching it: look again soon
        }
    }

    private String refill(String key, String product) {
        String price = redis.get(key);         // look once more: it may have just arrived
        if (price == null) {
            price = database.price(product);
            redis.set(key, price, SetParams.setParams().ex(60));
        }
        return price;
    }
}
