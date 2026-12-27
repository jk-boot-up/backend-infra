package com.jk.explore.infra.redis;

import redis.clients.jedis.RedisClient;
import redis.clients.jedis.params.SetParams;

/** Shows a price: looks in Redis first, and goes to the database only when it must. */
public final class ProductPage {

    static final int SECONDS_TO_KEEP = 60;

    private final RedisClient redis;
    private final Warehouse database;

    public ProductPage(RedisClient redis, Warehouse database) {
        this.redis = redis;
        this.database = database;
    }

    public String price(String product) {
        String key = "price:" + product;
        String price = redis.get(key);
        if (price != null) {
            return price;                       // found: a hit
        }
        price = database.price(product);        // not found: a miss
        redis.set(key, price, SetParams.setParams().ex(SECONDS_TO_KEEP));
        return price;
    }

    /** Changes the database first, then throws the old copy away. */
    public void changePrice(String product, String price) {
        database.stock(product, price);
        redis.del("price:" + product);
    }
}
