package com.jk.explore.infra.infinispan;

import jakarta.transaction.TransactionManager;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.TimeUnit;
import java.util.logging.Level;
import java.util.logging.Logger;
import org.infinispan.Cache;
import org.infinispan.configuration.cache.CacheMode;
import org.infinispan.configuration.cache.Configuration;
import org.infinispan.configuration.cache.ConfigurationBuilder;
import org.infinispan.configuration.cache.TransactionMode;
import org.infinispan.configuration.global.GlobalConfigurationBuilder;
import org.infinispan.context.Flag;
import org.infinispan.manager.DefaultCacheManager;
import org.infinispan.transaction.LockingMode;
import org.infinispan.transaction.lookup.EmbeddedTransactionManagerLookup;

/** A day at the three front desks of a hotel chain. */
public final class HotelChain {

    /** Held here so the setting is not lost: Java forgets loggers that nobody holds. */
    private static final List<Logger> QUIET = List.of(Logger.getLogger("org.infinispan"), Logger.getLogger("org.jgroups"));

    private HotelChain() {
    }

    public static void main(String[] args) throws Exception {
        System.out.print(run());
    }

    public static String run() throws Exception {
        QUIET.forEach(logger -> logger.setLevel(Level.SEVERE));
        Story story = new Story();
        String cluster = "hotels-" + UUID.randomUUID();
        List<DefaultCacheManager> desks = new ArrayList<>();
        try {
            for (int i = 0; i < 3; i++) {
                desks.add(desk(cluster));
            }
            for (DefaultCacheManager desk : desks) {
                for (String name : List.of("prices", "guests", "bookings")) {
                    desk.getCache(name);
                }
            }
            waitForDesks(desks.getFirst(), 3);
            Cache<String, String> first = desks.get(0).getCache("prices");

            story.moment("PRICES AT EVERY DESK");
            first.put("double room", "90");
            int holding = 0;
            for (DefaultCacheManager desk : desks) {
                Cache<String, String> prices = desk.getCache("prices");
                holding += heldHere(prices, "double room") ? 1 : 0;
            }
            story.say("one desk writes the price of a double room: 90");
            story.say("desks that hold the price themselves: " + holding + " of 3");

            story.moment("GUEST CARDS SHARED OUT");
            Cache<String, String> guests = desks.get(0).getCache("guests");
            for (int i = 1; i <= 100; i++) {
                guests.put("guest " + i, "card " + i);
            }
            int copies = 0;
            for (DefaultCacheManager desk : desks) {
                Cache<String, String> here = desk.getCache("guests");
                for (int i = 1; i <= 100; i++) {
                    copies += heldHere(here, "guest " + i) ? 1 : 0;
                }
            }
            story.say("100 guest cards, copies kept in the whole chain: " + copies);
            story.say("any desk can still read any card: " + desks.get(2).<String, String>getCache("guests").get("guest 57"));

            story.moment("THE LAST ROOM");
            Cache<String, String> atNorth = desks.get(0).getCache("bookings");
            Cache<String, String> atSouth = desks.get(1).getCache("bookings");
            story.say("north books room 12 for Ines: " + result(atNorth.putIfAbsent("room 12", "Ines")));
            story.say("south books room 12 for Tom: " + result(atSouth.putIfAbsent("room 12", "Tom")));

            story.moment("ALL OR NOTHING");
            TransactionManager transactions = atNorth.getAdvancedCache().getTransactionManager();
            transactions.begin();
            atNorth.put("room 14", "Vera");
            atNorth.put("parking 3", "Vera");
            transactions.rollback();
            story.say("payment failed, so undo: room 14 = " + atSouth.get("room 14") + ", parking 3 = " + atSouth.get("parking 3"));
            transactions.begin();
            atNorth.put("room 14", "Vera");
            atNorth.put("parking 3", "Vera");
            transactions.commit();
            story.say("payment worked: room 14 = " + atSouth.get("room 14") + ", parking 3 = " + atSouth.get("parking 3"));

            story.moment("A DOOR KEY THAT STOPS WORKING");
            first.put("key for room 12", "opens", 400, TimeUnit.MILLISECONDS);
            story.say("at once: " + first.get("key for room 12"));
            Thread.sleep(700);
            story.say("after its time is up: " + first.get("key for room 12"));

            story.moment("A DESK CLOSES");
            desks.get(2).stop();
            waitForDesks(desks.getFirst(), 2);
            int found = 0;
            for (int i = 1; i <= 100; i++) {
                found += guests.get("guest " + i) != null ? 1 : 0;
            }
            story.say("desks left: 2, guest cards still found: " + found);
        } finally {
            for (DefaultCacheManager desk : desks) {
                desk.stop();
            }
        }
        return story.text();
    }

    private static String result(String alreadyBookedFor) {
        return alreadyBookedFor == null ? "BOOKED" : "SORRY, taken by " + alreadyBookedFor;
    }

    private static boolean heldHere(Cache<String, String> cache, String key) {
        return cache.getAdvancedCache().withFlags(Flag.CACHE_MODE_LOCAL).containsKey(key);
    }

    private static void waitForDesks(DefaultCacheManager desk, int count) throws InterruptedException {
        long end = System.nanoTime() + TimeUnit.SECONDS.toNanos(30);
        while (desk.getMembers().size() != count || desk.getCache("guests").getAdvancedCache()
                .getDistributionManager().getCacheTopology().getMembers().size() != count
                || desk.getCache("guests").getAdvancedCache().getDistributionManager().isRehashInProgress()) {
            if (System.nanoTime() > end) {
                throw new IllegalStateException("The desks did not find each other");
            }
            Thread.sleep(50);
        }
    }

    private static DefaultCacheManager desk(String cluster) {
        GlobalConfigurationBuilder global = GlobalConfigurationBuilder.defaultClusteredBuilder();
        global.transport().clusterName(cluster).addProperty("configurationFile", "desks-on-this-computer.xml");
        global.jmx().enabled(false);
        DefaultCacheManager manager = new DefaultCacheManager(global.build());
        manager.defineConfiguration("prices", new ConfigurationBuilder()
                .clustering().cacheMode(CacheMode.REPL_SYNC).build());
        manager.defineConfiguration("guests", new ConfigurationBuilder()
                .clustering().cacheMode(CacheMode.DIST_SYNC).hash().numOwners(2).build());
        Configuration careful = new ConfigurationBuilder().clustering().cacheMode(CacheMode.REPL_SYNC)
                .transaction().mode(TransactionMode.NON_XA).lockingMode(LockingMode.PESSIMISTIC)
                .transactionManagerLookup(new EmbeddedTransactionManagerLookup()).build();
        manager.defineConfiguration("bookings", careful);
        return manager;
    }
}
