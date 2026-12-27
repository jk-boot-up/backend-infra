package com.jk.explore.infra.ehcache;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.Comparator;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import org.ehcache.Cache;
import org.ehcache.CacheManager;
import org.ehcache.PersistentCacheManager;
import org.ehcache.config.builders.CacheConfigurationBuilder;
import org.ehcache.config.builders.CacheEventListenerConfigurationBuilder;
import org.ehcache.config.builders.CacheManagerBuilder;
import org.ehcache.config.builders.ExpiryPolicyBuilder;
import org.ehcache.config.builders.ResourcePoolsBuilder;
import org.ehcache.config.units.EntryUnit;
import org.ehcache.config.units.MemoryUnit;
import org.ehcache.event.EventType;

/** Two days at a travel money desk that keeps exchange rates close at hand. */
public final class MoneyDesk {

    private MoneyDesk() {
    }

    public static void main(String[] args) throws Exception {
        System.out.print(run());
    }

    public static String run() throws Exception {
        Story story = new Story();
        rates(story);
        smallDrawer(story);
        closingTime(story);
        return story.text();
    }

    private static void rates(Story story) {
        HeadOffice office = new HeadOffice();
        office.publish("USD", "1.10");
        DeskClock clock = new DeskClock();
        try (CacheManager manager = CacheManagerBuilder.newCacheManagerBuilder().using(clock).build(true)) {
            Cache<String, String> rates = manager.createCache("rates", CacheConfigurationBuilder
                    .newCacheConfigurationBuilder(String.class, String.class, ResourcePoolsBuilder.heap(100))
                    .withExpiry(ExpiryPolicyBuilder.timeToLiveExpiration(Duration.ofMinutes(10)))
                    .withLoaderWriter(office));

            story.moment("THE FIRST CUSTOMER");
            for (int customer = 1; customer <= 3; customer++) {
                story.say("customer " + customer + ": one euro is " + rates.get("USD") + " dollars");
            }
            story.say("questions to head office: " + office.questions());

            story.moment("A RATE RUNS OUT");
            office.publish("USD", "1.12");
            clock.pass(Duration.ofMinutes(9));
            story.say("after 9 minutes the desk says: " + rates.get("USD"));
            clock.pass(Duration.ofMinutes(2));
            story.say("after 11 minutes it asks again: " + rates.get("USD"));

            story.moment("HEAD OFFICE SENDS A NEW RATE");
            rates.put("USD", "1.15");
            story.say("the desk writes 1.15 once");
            story.say("the desk says: " + rates.get("USD") + ", head office says: " + office.officialRate("USD"));
        }
    }

    private static void smallDrawer(Story story) {
        story.moment("THE DRAWER IS SMALL");
        AtomicInteger dropped = new AtomicInteger();
        var listener = CacheEventListenerConfigurationBuilder
                .newEventListenerConfiguration(event -> dropped.incrementAndGet(), EventType.EVICTED)
                .unordered().synchronous();
        try (CacheManager manager = CacheManagerBuilder.newCacheManagerBuilder().build(true)) {
            Cache<Integer, String> drawer = manager.createCache("drawer", CacheConfigurationBuilder
                    .newCacheConfigurationBuilder(Integer.class, String.class, ResourcePoolsBuilder.heap(5))
                    .withService(listener));
            for (int slip = 1; slip <= 12; slip++) {
                drawer.put(slip, "slip " + slip);
            }
            int left = 0;
            for (Cache.Entry<Integer, String> ignored : drawer) {
                left++;
            }
            story.say("12 slips put in, room for 5");
            story.say("slips in the drawer: " + left + ", slips thrown out: " + dropped.get());
        }
    }

    private static void closingTime(Story story) throws IOException {
        story.moment("CLOSING TIME");
        Path cabinet = Files.createTempDirectory("money-desk");
        try {
            try (PersistentCacheManager today = open(cabinet.toFile())) {
                today.getCache("cabinet", String.class, String.class).put("USD", "1.15");
                today.getCache("counter", String.class, String.class).put("USD", "1.15");
                story.say("evening: the rate is on the counter and in the cabinet");
            }
            try (PersistentCacheManager tomorrow = open(cabinet.toFile())) {
                story.say("morning, on the counter (memory): " + tomorrow.getCache("counter", String.class, String.class).get("USD") + "  <- EMPTY");
                story.say("morning, in the cabinet (disk): " + tomorrow.getCache("cabinet", String.class, String.class).get("USD"));
            }
        } finally {
            deleteAll(cabinet);
        }
    }

    private static PersistentCacheManager open(File folder) {
        return CacheManagerBuilder.newCacheManagerBuilder()
                .with(CacheManagerBuilder.persistence(folder))
                .withCache("counter", CacheConfigurationBuilder.newCacheConfigurationBuilder(
                        String.class, String.class, ResourcePoolsBuilder.heap(10)))
                .withCache("cabinet", CacheConfigurationBuilder.newCacheConfigurationBuilder(
                        String.class, String.class, ResourcePoolsBuilder.newResourcePoolsBuilder()
                                .heap(10, EntryUnit.ENTRIES)
                                .disk(5, MemoryUnit.MB, true)))
                .build(true);
    }

    private static void deleteAll(Path folder) throws IOException {
        List<Path> paths;
        try (var walk = Files.walk(folder)) {
            paths = walk.sorted(Comparator.reverseOrder()).toList();
        }
        for (Path path : paths) {
            Files.delete(path);
        }
    }
}
