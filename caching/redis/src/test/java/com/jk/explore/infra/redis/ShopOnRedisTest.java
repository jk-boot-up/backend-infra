package com.jk.explore.infra.redis;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import redis.clients.jedis.RedisClient;

/** Each piece of the shop against a real Redis. Needs Docker. */
@Tag("integration")
class ShopOnRedisTest {

    private static RedisServer server;
    private RedisClient redis;

    @BeforeAll
    static void start() {
        server = RedisServer.start("--save", "");
    }

    @AfterAll
    static void stop() {
        server.close();
    }

    @BeforeEach
    void empty() {
        redis = server.client();
        redis.flushAll();
    }

    @Test
    void aPriceIsFetchedOnceAndExpires() {
        Warehouse database = new Warehouse().stock("kettle", "25");
        ProductPage page = new ProductPage(redis, database);
        assertEquals("25", page.price("kettle"));
        assertEquals("25", page.price("kettle"));
        assertEquals(1, database.trips());
        long ttl = redis.ttl("price:kettle");
        assertTrue(ttl > 0 && ttl <= ProductPage.SECONDS_TO_KEEP);
    }

    @Test
    void aChangedPriceShowsAtOnce() {
        ProductPage page = new ProductPage(redis, new Warehouse().stock("kettle", "25"));
        page.price("kettle");
        page.changePrice("kettle", "20");
        assertEquals("20", page.price("kettle"));
    }

    @Test
    void theBasketAddsUpAndTheRecentListStaysShort() {
        Basket ana = new Basket(redis, "ana");
        ana.add("mug", 2);
        ana.add("mug", 1);
        List.of("a", "b", "c", "d").forEach(ana::viewed);
        assertEquals(Map.of("mug", "3"), ana.contents());
        assertEquals(List.of("d", "c", "b"), ana.recent());
        assertTrue(new Basket(redis, "ben").contents().isEmpty());
    }

    @Test
    void visitorsCountOnceAndBestSellersAreRanked() {
        Popularity shop = new Popularity(redis);
        assertTrue(shop.visit("ana"));
        assertFalse(shop.visit("ana"));
        assertEquals(1, shop.visitors());
        shop.sold("mug", 1);
        shop.sold("lamp", 2);
        assertEquals(List.of("lamp 2", "mug 1"), shop.top(5));
    }

    @Test
    void theScriptRefusesWhenThereIsNotEnough() {
        FlashSale sale = new FlashSale(redis, "mug", 2);
        assertFalse(sale.take(3));
        assertEquals(2, sale.left());
        assertTrue(sale.take(2));
        assertFalse(sale.take(1));
        assertEquals(0, sale.left());
    }

    @Test
    void anUnfinishedOrderIsTakenOver() {
        OrderLine line = new OrderLine(redis);
        line.add("1");
        assertTrue(line.next("ben").isPresent());
        assertTrue(line.next("cara").isEmpty());
        assertEquals(1, line.unfinished());
        line.takeOver("cara").forEach(line::done);
        assertEquals(0, line.unfinished());
    }

    @Test
    void theGuardLeavesNoLockBehind() throws Exception {
        Warehouse database = new Warehouse().stock("mug", "8");
        assertEquals("8", new GuardedPage(redis, database).price("mug"));
        assertNull(redis.get("lock:mug"));
        assertEquals(1, database.trips());
    }

    @Test
    void aRealClusterAgreesWithTheHandWrittenSlots() {
        try (ShopCluster cluster = new ShopCluster()) {
            for (String key : List.of("price:kettle", "price:mug", "basket:{ana}", "recent:{ana}")) {
                assertEquals("" + Slots.of(key), cluster.ask(7001, "cluster", "keyslot", key));
            }
        }
    }
}
