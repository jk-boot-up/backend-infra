package com.jk.explore.infra.redis;

import java.util.List;
import redis.clients.jedis.RedisClient;

/** Takes items out of stock, without ever selling more than there are. */
public final class FlashSale {

    /** Looks and takes in one step: Redis runs the whole script before anything else. */
    private static final String TAKE = """
            local left = tonumber(redis.call('GET', KEYS[1]))
            local wanted = tonumber(ARGV[1])
            if left < wanted then return 0 end
            redis.call('DECRBY', KEYS[1], wanted)
            return 1
            """;

    private final RedisClient redis;
    private final String key;

    public FlashSale(RedisClient redis, String product, int stock) {
        this.redis = redis;
        this.key = "stock:" + product;
        redis.set(key, Integer.toString(stock));
    }

    public int left() {
        return Integer.parseInt(redis.get(key));
    }

    /** The mistake: writes back a number worked out from an earlier look. */
    public void writeBack(int stock) {
        redis.set(key, Integer.toString(stock));
    }

    /** One atomic step: takes one and returns what is left. */
    public long takeOne() {
        return redis.decr(key);
    }

    /** Takes the quantity only when there is enough. */
    public boolean take(int quantity) {
        Object answer = redis.eval(TAKE, List.of(key), List.of(Integer.toString(quantity)));
        return Long.valueOf(1).equals(answer);
    }
}
