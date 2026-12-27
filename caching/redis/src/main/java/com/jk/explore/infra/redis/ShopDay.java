package com.jk.explore.infra.redis;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.CyclicBarrier;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import redis.clients.jedis.JedisPubSub;
import redis.clients.jedis.Pipeline;
import redis.clients.jedis.RedisClient;
import redis.clients.jedis.Response;
import redis.clients.jedis.exceptions.JedisDataException;
import redis.clients.jedis.params.SetParams;
import redis.clients.jedis.resps.StreamEntry;

/** One day at a small online shop, played against real Redis servers: every moment prints what happened. */
public final class ShopDay {

    private final StringBuilder out = new StringBuilder();

    public static void main(String[] args) throws Exception {
        System.out.print(run());
    }

    /** Everything the day prints. Only values that are the same on every run are printed. */
    public static String run() throws Exception {
        ShopDay day = new ShopDay();
        try (RedisServer server = RedisServer.start("--save", "")) {
            RedisClient redis = server.client();
            day.oneValue(redis);
            day.cache(redis);
            day.staleCopy(redis);
            day.basket(redis);
            day.popularity(redis);
            day.lastItem(redis);
            day.flashSale(redis);
            day.roundTrips(redis);
            day.messages(redis);
            day.rush(redis);
        }
        day.memoryFull();
        day.crash();
        day.secondCopy();
        day.cluster();
        return day.out.toString();
    }

    // ------ the morning

    private void oneValue(RedisClient redis) {
        moment("A NOTE BY THE TILL");
        say("SET price:kettle 25    -> " + redis.set("price:kettle", "25"));
        say("GET price:kettle       -> " + redis.get("price:kettle"));
        say("EXISTS price:kettle    -> " + (redis.exists("price:kettle") ? 1 : 0));
        say("DEL price:kettle       -> " + redis.del("price:kettle"));
        say("GET price:kettle       -> " + nil(redis.get("price:kettle")));
    }

    private void cache(RedisClient redis) {
        moment("LOOK AT THE NOTES FIRST");
        Warehouse slow = new Warehouse().stock("kettle", "25");
        part("WITHOUT REDIS");
        for (int visit = 1; visit <= 5; visit++) {
            slow.price("kettle");
        }
        item("5 visits, trips to the database: " + slow.trips());

        Warehouse database = new Warehouse().stock("kettle", "25");
        ProductPage page = new ProductPage(redis, database);
        part("WITH REDIS");
        for (int visit = 1; visit <= 5; visit++) {
            int before = database.trips();
            String price = page.price("kettle");
            item("visit " + visit + ": price " + price + (database.trips() > before ? "  MISS, asked the database" : "  HIT, from Redis"));
        }
        item("5 visits, trips to the database: " + database.trips());
    }

    private void staleCopy(RedisClient redis) {
        moment("THE PRICE CHANGES");
        redis.del("price:kettle");
        Warehouse database = new Warehouse().stock("kettle", "25");
        ProductPage page = new ProductPage(redis, database);
        page.price("kettle");
        part("BEFORE THE FIX");
        item("seconds this copy may live: " + redis.ttl("price:kettle"));
        database.stock("kettle", "20");
        item("the shop changes the price in the database to 20");
        item("the page still shows: " + page.price("kettle") + "  <- OUT OF DATE");
        part("AFTER THE FIX");
        page.changePrice("kettle", "20");
        item("change the database, then delete the copy");
        item("the page now shows: " + page.price("kettle"));
        part("TIME RUNS OUT");
        redis.set("offer:today", "10 percent off", SetParams.setParams().px(300));
        item("GET offer:today        -> " + redis.get("offer:today"));
        RedisServer.waitFor(() -> redis.get("offer:today") == null);
        item("a moment later         -> " + nil(redis.get("offer:today")));
    }

    private void basket(RedisClient redis) {
        moment("ANA GOES SHOPPING");
        Basket ana = new Basket(redis, "ana");
        part("THE BASKET (a hash)");
        ana.add("kettle", 1);
        ana.add("mug", 2);
        item("Ana adds 1 kettle and 2 mugs");
        item("Ana adds 1 more mug    -> mug " + ana.add("mug", 1));
        ana.contents().forEach((product, quantity) -> item("  " + product + " = " + quantity));
        part("RECENTLY VIEWED (a list, newest first)");
        for (String product : List.of("lamp", "kettle", "mug", "teapot")) {
            ana.viewed(product);
        }
        item("viewed: lamp, kettle, mug, teapot");
        item("kept:   " + String.join(", ", ana.recent()));
    }

    private void popularity(RedisClient redis) {
        moment("THE FRONT PAGE");
        Popularity shop = new Popularity(redis);
        part("VISITORS (a set, no repeats)");
        for (String shopper : List.of("ana", "ben", "ana", "cara", "ana")) {
            item(shopper + (shop.visit(shopper) ? "  added" : "  already there"));
        }
        item("different visitors: " + shop.visitors());
        part("BEST SELLERS (a sorted set)");
        shop.sold("kettle", 3);
        shop.sold("mug", 5);
        shop.sold("lamp", 1);
        item("top 3: " + String.join(", ", shop.top(3)));
        shop.sold("kettle", 4);
        item("4 more kettles sold");
        item("top 3: " + String.join(", ", shop.top(3)));
    }

    // ------ the sale

    private void lastItem(RedisClient redis) {
        moment("THE LAST LAMP");
        part("BEFORE THE FIX (look, then write)");
        FlashSale lamp = new FlashSale(redis, "lamp", 1);
        int anaSees = lamp.left();
        int benSees = lamp.left();
        item("Ana looks: " + anaSees + " left");
        item("Ben looks: " + benSees + " left");
        lamp.writeBack(anaSees - 1);
        item("Ana buys, writes " + lamp.left());
        lamp.writeBack(benSees - 1);
        item("Ben buys, writes " + lamp.left());
        item("lamps in stock: 1, lamps sold: 2  <- SOLD TWICE");
        part("AFTER THE FIX (one step, DECR)");
        lamp = new FlashSale(redis, "lamp", 1);
        long ana = lamp.takeOne();
        long ben = lamp.takeOne();
        item("Ana takes one -> " + ana + "   " + (ana >= 0 ? "SOLD" : "SORRY, SOLD OUT"));
        item("Ben takes one -> " + ben + "  " + (ben >= 0 ? "SOLD" : "SORRY, SOLD OUT"));
    }

    private void flashSale(RedisClient redis) throws Exception {
        moment("THE SALE OPENS");
        int shoppers = 100;
        part("BEFORE THE FIX (check, then take)");
        FlashSale careless = new FlashSale(redis, "kettle", 10);
        CyclicBarrier everyoneHasLooked = new CyclicBarrier(shoppers);
        long sold = together(shoppers, () -> {
            boolean enough = careless.left() >= 1;
            everyoneHasLooked.await();
            if (enough) {
                careless.takeOne();
            }
            return enough;
        });
        item("10 kettles, 100 shoppers at once");
        item("sold: " + sold + ", left in stock: " + careless.left() + "  <- IMPOSSIBLE");
        part("AFTER THE FIX (one script)");
        FlashSale safe = new FlashSale(redis, "kettle", 10);
        sold = together(shoppers, () -> safe.take(1));
        item("10 kettles, 100 shoppers at once");
        item("sold: " + sold + ", refused: " + (shoppers - sold) + ", left in stock: " + safe.left());
        FlashSale mugs = new FlashSale(redis, "mug", 2);
        item("2 mugs left, Ben wants 3: " + (mugs.take(3) ? "sold" : "refused") + ", still " + mugs.left() + " left");
    }

    private void roundTrips(RedisClient redis) {
        moment("FEWER TRIPS");
        for (int i = 1; i <= 100; i++) {
            redis.set("price:item" + i, "" + i);
        }
        long before = messagesReceived(redis);
        for (int i = 1; i <= 100; i++) {
            redis.get("price:item" + i);
        }
        long oneByOne = messagesReceived(redis) - before - 1;       // the question itself is one message
        item("100 prices, asked one by one");
        item("  messages Redis received: " + oneByOne);

        before = messagesReceived(redis);
        List<Response<String>> answers = new ArrayList<>();
        try (Pipeline together = redis.pipelined()) {
            for (int i = 1; i <= 100; i++) {
                answers.add(together.get("price:item" + i));
            }
            together.sync();                                        // send them all, read all answers
        }
        long inOneGo = messagesReceived(redis) - before - 1;
        item("100 prices, asked in one pipeline");
        item("  messages Redis received: " + inOneGo);
        item("  answers: " + answers.size() + ", first " + answers.getFirst().get() + ", last " + answers.getLast().get());
    }

    private void messages(RedisClient redis) throws Exception {
        moment("TELLING THE PACKERS");
        part("A LOUDSPEAKER (publish and subscribe)");
        CountDownLatch listening = new CountDownLatch(1);
        CountDownLatch heard = new CountDownLatch(1);
        JedisPubSub packer = new JedisPubSub() {
            @Override
            public void onSubscribe(String channel, int count) {
                listening.countDown();
            }

            @Override
            public void onMessage(String channel, String message) {
                heard.countDown();
            }
        };
        Thread room = Thread.ofVirtual().start(() -> redis.subscribe(packer, "orders:live"));
        listening.await();
        item("order 101, packer listening: heard by " + redis.publish("orders:live", "101"));
        heard.await();
        packer.unsubscribe();
        room.join();
        item("order 102, packer at lunch:  heard by " + redis.publish("orders:live", "102") + "  <- LOST");

        part("A LINE OF ORDERS (a stream)");
        OrderLine line = new OrderLine(redis);
        line.add("201");
        line.add("202");
        item("orders 201 and 202 arrive, nobody is there: " + line.length() + " waiting");
        StreamEntry first = line.next("sam").orElseThrow();
        item("Sam takes order " + first.getFields().get("order") + ", then his computer stops");
        StreamEntry second = line.next("rita").orElseThrow();
        line.done(second);
        item("Rita takes order " + second.getFields().get("order") + " and finishes it");
        item("taken but not finished: " + line.unfinished());
        for (StreamEntry left : line.takeOver("rita")) {
            item("Rita takes over order " + left.getFields().get("order") + " and finishes it");
            line.done(left);
        }
        item("taken but not finished: " + line.unfinished());
    }

    // ------ the evening

    private void rush(RedisClient redis) throws Exception {
        moment("EVERYONE ASKS AT ONCE");
        int shoppers = 50;
        redis.del("price:kettle");
        Warehouse crowded = new Warehouse().stock("kettle", "20");
        CyclicBarrier allMissed = new CyclicBarrier(shoppers);
        part("BEFORE THE FIX");
        together(shoppers, () -> {
            boolean missing = redis.get("price:kettle") == null;
            allMissed.await();
            if (missing) {
                redis.set("price:kettle", crowded.price("kettle"));
            }
            return true;
        });
        item("the copy has just expired, 50 shoppers ask");
        item("trips to the database: " + crowded.trips());
        part("AFTER THE FIX (one lock)");
        redis.del("price:kettle");
        Warehouse calm = new Warehouse().stock("kettle", "20");
        GuardedPage page = new GuardedPage(redis, calm);
        long served = together(shoppers, () -> "20".equals(page.price("kettle")));
        item("the copy has just expired, 50 shoppers ask");
        item("trips to the database: " + calm.trips());
        item("shoppers who got the price: " + served);
    }

    private void memoryFull() {
        moment("THE NOTEPAD IS FULL");
        String photo = "x".repeat(200_000);
        try (RedisServer small = RedisServer.start("--save", "", "--maxmemory", "6mb", "--maxmemory-samples", "64")) {
            RedisClient redis = small.client();
            part("noeviction (never throw anything away)");
            int stored = 0;
            String refused = null;
            while (refused == null && stored < 100) {
                try {
                    redis.set("photo:" + (stored + 1), photo);
                    stored++;
                } catch (JedisDataException e) {
                    refused = e.getMessage();
                }
            }
            item("adding photos until the memory is full");
            item("next photo: " + refused.substring(0, refused.indexOf(" when")) + "  <- REFUSED");
            part("allkeys-lru (throw out the least recently used)");
            redis.configSet("maxmemory-policy", "allkeys-lru");
            RedisServer.pause(2_100);                    // Redis remembers the last use in whole seconds
            for (int i = 1; i <= 3; i++) {
                redis.get("photo:1");                    // the popular one
                redis.set("new:" + i, photo);
            }
            long gone = stored + 3 - redis.dbSize();
            item("photo 1 is looked at, the others are not");
            item("3 new photos stored: " + (redis.exists("new:1") && redis.exists("new:2") && redis.exists("new:3")));
            item("photo 1 still there: " + redis.exists("photo:1"));
            item("some unused photos thrown out: " + (gone > 0));
        }
    }

    private void crash() {
        moment("THE POWER GOES OUT");
        part("KEPT IN MEMORY ONLY");
        try (RedisServer server = RedisServer.start("--save", "")) {
            powerCut(server);
        }
        part("ALSO WRITTEN TO DISK (append-only file)");
        try (RedisServer server = RedisServer.start("--save", "", "--appendonly", "yes", "--appendfsync", "always")) {
            powerCut(server);
        }
    }

    private void powerCut(RedisServer server) {
        new Basket(server.client(), "ana").add("mug", 3);
        item("Ana's basket before: " + new Basket(server.client(), "ana").contents());
        server.crash();
        server.startAgain();
        var after = new Basket(server.client(), "ana").contents();
        item("power cut, restart, basket after: " + after + (after.isEmpty() ? "  <- GONE" : "  <- SAFE"));
    }

    private void secondCopy() {
        moment("A SECOND SERVER");
        String network = "shop-net-" + ProcessHandle.current().pid();
        RedisServer.run("docker", "network", "create", network);
        try (RedisServer main = RedisServer.startOn(network, "--save", "");
                RedisServer copy = RedisServer.startOn(network, "--save", "", "--replicaof", main.name(), "6379")) {
            RedisServer.waitFor(() -> copy.exec("redis-cli", "info", "replication").contains("master_link_status:up"));
            part("TWO SERVERS");
            main.client().set("price:kettle", "20");
            RedisServer.waitFor(() -> copy.client().get("price:kettle") != null);
            item("write to the main server: price:kettle = 20");
            item("read from the copy:       price:kettle = " + copy.client().get("price:kettle"));
            item("write to the copy:        " + firstWord(() -> copy.client().set("price:kettle", "1")) + "  <- REFUSED");
            part("THE MAIN SERVER DIES");
            main.crash();
            item("read from the copy:       price:kettle = " + copy.client().get("price:kettle"));
            copy.exec("redis-cli", "replicaof", "no", "one");
            item("promote the copy:         it is the main server now");
            item("write to it:              " + copy.client().set("price:kettle", "18"));
        } finally {
            RedisServer.run("docker", "network", "rm", network);
        }
    }

    private void cluster() {
        moment("THE SHOP OUTGROWS ONE SERVER");
        try (ShopCluster cluster = new ShopCluster()) {
            part("WHICH SLOT (checksum, divided by 16384, keep the remainder)");
            for (String key : List.of("price:kettle", "price:mug", "price:lamp")) {
                int sum = Slots.checksum(key);
                item(String.format("%-13s checksum %5d -> slot %5d", key, sum, Slots.of(key)));
            }
            part("ASKING THE FIRST SERVER");
            item("SET price:kettle 20    -> " + cluster.ask(7001, "SET", "price:kettle", "20"));
            item("SET price:lamp 40      -> " + cluster.ask(7001, "SET", "price:lamp", "40"));
            item("following directions   -> " + cluster.askAndFollow(7001, "SET", "price:lamp", "40"));
            part("KEEPING ANA'S DATA TOGETHER");
            item("basket:{ana}  slot " + Slots.of("basket:{ana}"));
            item("recent:{ana}  slot " + Slots.of("recent:{ana}"));
        }
    }

    // ----------------------------------------------------------- helpers

    /** Runs the same job for many shoppers at the same time, and counts the ones that said yes. */
    private static long together(int shoppers, Callable<Boolean> job) throws Exception {
        long yes = 0;
        try (ExecutorService crowd = Executors.newVirtualThreadPerTaskExecutor()) {
            List<Future<Boolean>> results = new ArrayList<>();
            for (int i = 0; i < shoppers; i++) {
                results.add(crowd.submit(job));
            }
            for (Future<Boolean> result : results) {
                yes += result.get() ? 1 : 0;
            }
        }
        return yes;
    }

    /** How many times Redis has read from the network, by its own count. */
    private static long messagesReceived(RedisClient redis) {
        Matcher m = Pattern.compile("total_reads_processed:(\\d+)").matcher(redis.info("stats"));
        if (!m.find()) {
            throw new IllegalStateException("no total_reads_processed in INFO");
        }
        return Long.parseLong(m.group(1));
    }

    private static String firstWord(Runnable write) {
        try {
            write.run();
            return "accepted";
        } catch (JedisDataException e) {
            return e.getMessage().split(" ")[0];
        }
    }

    private static String nil(String value) {
        return value == null ? "(nil)" : value;
    }

    private void moment(String title) {
        out.append(out.isEmpty() ? "" : "\n").append("== ").append(title).append(" ==\n");
    }

    private void part(String title) {
        out.append("  ").append(title).append(":\n");
    }

    private void say(String line) {
        out.append("  ").append(line).append('\n');
    }

    private void item(String line) {
        out.append("    ").append(line).append('\n');
    }
}
