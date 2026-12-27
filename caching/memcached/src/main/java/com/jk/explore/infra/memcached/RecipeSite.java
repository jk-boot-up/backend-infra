package com.jk.explore.infra.memcached;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.stream.IntStream;
import net.rubyeye.xmemcached.GetsResponse;
import net.rubyeye.xmemcached.MemcachedClient;
import net.rubyeye.xmemcached.XMemcachedClientBuilder;
import net.rubyeye.xmemcached.impl.KetamaMemcachedSessionLocator;
import net.rubyeye.xmemcached.utils.AddrUtil;
import org.testcontainers.containers.GenericContainer;

/** A day on a recipe website that keeps finished pages in Memcached. */
public final class RecipeSite {

    static final String IMAGE = "memcached:1.6.47-alpine";

    private RecipeSite() {
    }

    public static void main(String[] args) throws Exception {
        System.out.print(run());
    }

    public static String run() throws Exception {
        Story story = new Story();
        List<GenericContainer<?>> servers = new ArrayList<>();
        try {
            for (int i = 0; i < 3; i++) {
                servers.add(Servers.local(IMAGE, 32, 11211));
                servers.getLast().start();
            }
            MemcachedClient one = client(servers.subList(0, 1));
            try {
                oneServer(story, one);
            } finally {
                one.shutdown();
            }
            MemcachedClient three = client(servers);
            try {
                threeServers(story, three, servers);
            } finally {
                three.shutdown();
            }
        } finally {
            servers.forEach(GenericContainer::stop);
        }
        return story.text();
    }

    private static void oneServer(Story story, MemcachedClient cache) throws Exception {
        story.moment("THE PANCAKE PAGE");
        RecipePages pages = new RecipePages(cache);
        for (int reader = 1; reader <= 3; reader++) {
            int before = pages.pagesBuilt();
            pages.page("pancakes");
            story.say("reader " + reader + ": " + (pages.pagesBuilt() > before ? "MISS, the page was built" : "HIT, the page was ready"));
        }

        story.moment("MANY PAGES IN ONE QUESTION");
        pages.page("soup");
        pages.page("salad");
        var found = cache.<String>get(List.of("page:pancakes", "page:soup", "page:salad", "page:cake"));
        story.say("asked for 4 pages at once, ready: " + found.size());

        story.moment("COUNTING READERS");
        try (var crowd = Executors.newFixedThreadPool(8)) {
            List<Future<Long>> clicks = new ArrayList<>();
            for (int i = 0; i < 1000; i++) {
                clicks.add(crowd.submit(() -> cache.incr("readers", 1, 1)));
            }
            for (Future<Long> click : clicks) {
                click.get();
            }
        }
        story.say("1000 readers at once, the counter says: " + cache.incr("readers", 0));

        story.moment("TWO EDITORS, ONE RECIPE");
        cache.set("text:pancakes", 0, "2 eggs");
        GetsResponse<String> readByKim = cache.gets("text:pancakes");
        GetsResponse<String> readByJo = cache.gets("text:pancakes");
        story.say("Kim and Jo both open the recipe: " + readByKim.getValue());
        story.say("Kim saves \"3 eggs\": " + saved(cache.cas("text:pancakes", 0, "3 eggs", readByKim.getCas())));
        story.say("Jo saves \"2 eggs, salt\": " + saved(cache.cas("text:pancakes", 0, "2 eggs, salt", readByJo.getCas())));
        story.say("the recipe says: " + cache.get("text:pancakes"));

        story.moment("YESTERDAY'S SPECIAL");
        cache.set("special", 1, "tomato soup");
        story.say("today: " + cache.get("special"));
        Thread.sleep(2300);
        story.say("when its time is up: " + cache.get("special"));
    }

    private static String saved(boolean worked) {
        return worked ? "SAVED" : "REFUSED, someone else changed it";
    }

    private static void threeServers(Story story, MemcachedClient cache, List<GenericContainer<?>> servers) throws Exception {
        story.moment("THREE SERVERS");
        cache.flushAll();
        List<String> names = IntStream.rangeClosed(1, 300).mapToObj(i -> "page:recipe-" + i).toList();
        for (String name : names) {
            cache.set(name, 0, "a page");
        }
        boolean everyServerUsed = true;
        for (var stats : cache.getStats().values()) {
            everyServerUsed &= Integer.parseInt(stats.get("curr_items")) > 0;
        }
        story.say("300 pages stored, every server holds a share: " + everyServerUsed);
        story.say("pages found: " + found(cache, names));

        story.moment("ONE SERVER STOPS");
        servers.get(2).stop();
        MemcachedClient two = client(servers.subList(0, 2));
        try {
            int left = found(two, names);
            story.say("some pages are gone: " + (left < 300) + ", most are still there: " + (left > 150));
            for (String name : names) {
                two.add(name, 0, "a page built again");
            }
            story.say("the site builds the missing ones again, pages found: " + found(two, names));
        } finally {
            two.shutdown();
        }
    }

    private static int found(MemcachedClient cache, List<String> names) throws Exception {
        return cache.<String>get(names).size();
    }

    /** Consistent hashing: when a server leaves, only the names it held move to another one. */
    private static MemcachedClient client(List<GenericContainer<?>> servers) throws Exception {
        String addresses = String.join(" ", servers.stream()
                .map(s -> "127.0.0.1:" + s.getMappedPort(11211)).toList());
        XMemcachedClientBuilder builder = new XMemcachedClientBuilder(AddrUtil.getAddresses(addresses));
        builder.setSessionLocator(new KetamaMemcachedSessionLocator());
        builder.setOpTimeout(5000);
        return builder.build();
    }
}
