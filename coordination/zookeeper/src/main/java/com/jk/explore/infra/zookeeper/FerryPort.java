package com.jk.explore.infra.zookeeper;

import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.Executors;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import org.apache.curator.framework.CuratorFramework;
import org.apache.curator.framework.CuratorFrameworkFactory;
import org.apache.curator.framework.recipes.cache.CuratorCache;
import org.apache.curator.framework.recipes.leader.LeaderLatch;
import org.apache.curator.framework.recipes.locks.InterProcessMutex;
import org.apache.curator.retry.RetryOneTime;
import org.apache.zookeeper.CreateMode;
import org.apache.zookeeper.KeeperException;
import org.apache.zookeeper.data.Stat;

/** A stormy day at a ferry port with three control rooms. */
public final class FerryPort {

    static final String IMAGE = "zookeeper:3.10.0";
    private static final List<String> NAMES = List.of("east", "north", "west");

    private FerryPort() {
    }

    public static void main(String[] args) throws Exception {
        System.out.print(run());
    }

    public static String run() throws Exception {
        Story story = new Story();
        try (var server = Servers.local(IMAGE, 256, 2181).withEnv("JVMFLAGS", "-Xmx128m").withEnv("ZOO_ADMINSERVER_ENABLED", "false")
                .waitingFor(new org.testcontainers.containers.wait.strategy.LogMessageWaitStrategy()
                        .withRegEx("(?s).*(binding to port|PrepRequestProcessor \\(sid:0\\) started).*"))) {
            server.start();
            List<CuratorFramework> rooms = new ArrayList<>();
            try {
                for (int i = 0; i < 3; i++) {
                    CuratorFramework room = CuratorFrameworkFactory.newClient("127.0.0.1:" + server.getMappedPort(2181),
                            5000, 15_000, new RetryOneTime(500));
                    room.start();
                    room.blockUntilConnected();
                    rooms.add(room);
                }
                day(story, rooms);
            } finally {
                rooms.forEach(CuratorFramework::close);
            }
        }
        return story.text();
    }

    private static void day(Story story, List<CuratorFramework> rooms) throws Exception {
        CuratorFramework watcher = rooms.getFirst();

        story.moment("WHO IS HERE?");
        for (int i = 0; i < 3; i++) {
            rooms.get(i).create().creatingParentsIfNeeded().withMode(CreateMode.EPHEMERAL).forPath("/rooms/" + NAMES.get(i));
        }
        story.say("control rooms: " + watcher.getChildren().forPath("/rooms").stream().sorted().toList());

        story.moment("THE STORM FLAG");
        watcher.create().forPath("/flag", bytes("green"));
        BlockingQueue<String> seen = new LinkedBlockingQueue<>();
        List<CuratorCache> eyes = new ArrayList<>();
        for (CuratorFramework room : rooms) {
            CuratorCache eye = CuratorCache.build(room, "/flag");
            eye.listenable().addListener((type, before, after) -> {
                if (after != null) {
                    seen.add(text(after.getData()));
                }
            });
            eye.start();
            eyes.add(eye);
        }
        story.say("every room sees the flag: " + List.of(next(seen), next(seen), next(seen)));
        rooms.get(1).setData().forPath("/flag", bytes("red"));
        story.say("the north room raises the storm flag, every room is told: " + List.of(next(seen), next(seen), next(seen)));
        eyes.forEach(CuratorCache::close);

        story.moment("WHO IS IN CHARGE?");
        List<LeaderLatch> votes = new ArrayList<>();
        for (int i = 0; i < 3; i++) {
            LeaderLatch vote = new LeaderLatch(rooms.get(i), "/leader", NAMES.get(i));
            vote.start();
            waitFor(() -> vote.getLeader().getId() != null && vote.getParticipants().stream().anyMatch(p -> p.getId().equals(vote.getId())));
            votes.add(vote);
        }
        waitFor(() -> leaders(votes) == 1);
        story.say("the rooms sign up one after the other, in charge: " + votes.getFirst().getLeader().getId());
        story.say("rooms that believe they are in charge: " + leaders(votes));

        story.moment("THE LEADER'S COMPUTER STOPS");
        rooms.getFirst().close();
        List<LeaderLatch> left = votes.subList(1, 3);
        waitFor(() -> leaders(left) == 1);
        story.say("the east room goes dark, in charge now: " + left.getFirst().getLeader().getId());
        waitFor(() -> rooms.get(1).getChildren().forPath("/rooms").size() == 2);
        story.say("control rooms: " + rooms.get(1).getChildren().forPath("/rooms").stream().sorted().toList());

        dock(story, rooms.subList(1, 3));
        sheet(story, rooms.get(1), rooms.get(2));
        for (LeaderLatch vote : left) {
            vote.close();
        }
    }

    private static void dock(Story story, List<CuratorFramework> rooms) throws Exception {
        story.moment("ONE SHIP AT A TIME");
        AtomicInteger inside = new AtomicInteger();
        AtomicInteger most = new AtomicInteger();
        AtomicInteger docked = new AtomicInteger();
        try (var ships = Executors.newFixedThreadPool(6)) {
            for (int i = 0; i < 6; i++) {
                CuratorFramework room = rooms.get(i % 2);
                ships.submit(() -> {
                    InterProcessMutex dock = new InterProcessMutex(room, "/dock");
                    dock.acquire();
                    try {
                        most.accumulateAndGet(inside.incrementAndGet(), Math::max);
                        Thread.sleep(30);
                        inside.decrementAndGet();
                        docked.incrementAndGet();
                    } finally {
                        dock.release();
                    }
                    return null;
                });
            }
        }
        story.say("six ships want the only dock, ships served: " + docked.get() + ", most ships in it at once: " + most.get());
    }

    private static void sheet(Story story, CuratorFramework north, CuratorFramework west) throws Exception {
        story.moment("TWO HANDS ON ONE SHEET");
        north.create().forPath("/timetable", bytes("9:00"));
        Stat readByNorth = new Stat();
        Stat readByWest = new Stat();
        north.getData().storingStatIn(readByNorth).forPath("/timetable");
        west.getData().storingStatIn(readByWest).forPath("/timetable");
        north.setData().withVersion(readByNorth.getVersion()).forPath("/timetable", bytes("9:30"));
        story.say("both rooms read 9:00, north writes 9:30: DONE");
        try {
            west.setData().withVersion(readByWest.getVersion()).forPath("/timetable", bytes("10:00"));
        } catch (KeeperException.BadVersionException e) {
            story.say("west writes 10:00: REFUSED, the sheet has changed, read it again");
        }
        story.say("the timetable says: " + text(west.getData().forPath("/timetable")));
    }

    private static long leaders(List<LeaderLatch> votes) {
        return votes.stream().filter(LeaderLatch::hasLeadership).count();
    }

    private static String next(BlockingQueue<String> seen) throws InterruptedException {
        String value = seen.poll(20, TimeUnit.SECONDS);
        if (value == null) {
            throw new IllegalStateException("Nobody was told");
        }
        return value;
    }

    private interface Check {
        boolean isTrue() throws Exception;
    }

    private static void waitFor(Check check) throws Exception {
        long end = System.nanoTime() + Duration.ofSeconds(40).toNanos();
        while (!check.isTrue()) {
            if (System.nanoTime() > end) {
                throw new IllegalStateException("The control rooms did not agree in time");
            }
            Thread.sleep(50);
        }
    }

    private static byte[] bytes(String text) {
        return text.getBytes(StandardCharsets.UTF_8);
    }

    private static String text(byte[] bytes) {
        return new String(bytes, StandardCharsets.UTF_8);
    }
}
