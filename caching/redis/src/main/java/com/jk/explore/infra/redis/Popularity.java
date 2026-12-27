package com.jk.explore.infra.redis;

import java.util.List;
import redis.clients.jedis.RedisClient;
import redis.clients.jedis.params.ZRangeParams;

/** Counts different visitors (a set) and ranks best sellers (a sorted set). */
public final class Popularity {

    private final RedisClient redis;

    public Popularity(RedisClient redis) {
        this.redis = redis;
    }

    /** True the first time a shopper visits today, false after that. */
    public boolean visit(String shopper) {
        return redis.sadd("visitors:today", shopper) == 1;
    }

    public long visitors() {
        return redis.scard("visitors:today");
    }

    public void sold(String product, int quantity) {
        redis.zincrby("bestsellers", quantity, product);
    }

    /** The top products, best first, as "mug 7". */
    public List<String> top(int howMany) {
        return redis.zrangeWithScores("bestsellers", ZRangeParams.zrangeParams(0, howMany - 1).rev()).stream()
                .map(t -> t.getElement() + " " + (int) t.getScore())
                .toList();
    }
}
