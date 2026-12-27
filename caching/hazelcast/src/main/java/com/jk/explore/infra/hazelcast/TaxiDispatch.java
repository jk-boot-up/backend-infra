package com.jk.explore.infra.hazelcast;

import com.hazelcast.config.Config;
import com.hazelcast.core.Hazelcast;
import com.hazelcast.core.HazelcastInstance;
import com.hazelcast.map.IMap;
import com.hazelcast.query.Predicates;
import com.hazelcast.topic.ITopic;
import java.util.ArrayList;
import java.util.List;
import java.util.TreeSet;
import java.util.UUID;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

/** One evening in three taxi offices that share a single board. */
public final class TaxiDispatch {

    private TaxiDispatch() {
    }

    public static void main(String[] args) throws Exception {
        System.out.print(run());
    }

    public static String run() throws Exception {
        Story story = new Story();
        String cluster = "taxis-" + UUID.randomUUID();
        List<HazelcastInstance> offices = new ArrayList<>();
        try {
            for (int i = 0; i < 3; i++) {
                offices.add(Hazelcast.newHazelcastInstance(settings(cluster)));
            }
            HazelcastInstance north = offices.get(0);
            HazelcastInstance south = offices.get(1);
            HazelcastInstance west = offices.get(2);

            story.moment("THREE OFFICES, ONE BOARD");
            story.say("offices connected: " + north.getCluster().getMembers().size());
            IMap<String, Taxi> northBoard = north.getMap("taxis");
            northBoard.set("taxi 1", new Taxi("station", ""));
            northBoard.set("taxi 2", new Taxi("airport", "Omar"));
            northBoard.set("taxi 3", new Taxi("airport", ""));
            IMap<String, Taxi> southBoard = south.getMap("taxis");
            story.say("north writes taxi 1, south reads: " + southBoard.get("taxi 1").area());

            story.moment("FINDING A FREE TAXI");
            var freeAtAirport = Predicates.<String, Taxi>and(
                    Predicates.equal("area", "airport"), Predicates.equal("customer", ""));
            story.say("free at the airport: " + new TreeSet<>(southBoard.keySet(freeAtAirport)));

            story.moment("TWO OFFICES, ONE TAXI");
            Taxi seenByNorth = northBoard.get("taxi 1");
            Taxi seenBySouth = southBoard.get("taxi 1");
            story.say("both offices look: free " + seenByNorth.isFree() + ", free " + seenBySouth.isFree());
            northBoard.set("taxi 1", new Taxi("station", "Lena"));
            southBoard.set("taxi 1", new Taxi("station", "Paul"));
            story.say("both write a name, the board says: " + northBoard.get("taxi 1").customer() + "  <- LENA IS FORGOTTEN");
            northBoard.set("taxi 1", new Taxi("station", ""));
            story.say("look and book in one step, Lena: " + northBoard.executeOnKey("taxi 1", new BookIfFree("Lena")));
            story.say("look and book in one step, Paul: " + southBoard.executeOnKey("taxi 1", new BookIfFree("Paul")));
            story.say("the board says: " + northBoard.get("taxi 1").customer());

            story.moment("CALLING EVERY OFFICE");
            CountDownLatch heard = new CountDownLatch(3);
            for (HazelcastInstance office : offices) {
                ITopic<String> radio = office.getTopic("radio");
                radio.addMessageListener(message -> heard.countDown());
            }
            north.getTopic("radio").publish("The bridge is closed");
            heard.await(20, TimeUnit.SECONDS);
            story.say("\"The bridge is closed\" was heard by " + (3 - heard.getCount()) + " offices");

            story.moment("AN OFFICE LOSES POWER");
            for (int i = 4; i <= 300; i++) {
                northBoard.set("taxi " + i, new Taxi("city", ""));
            }
            story.say("taxis on the board: " + northBoard.size());
            boolean westHeldSome = !west.<String, Taxi>getMap("taxis").localKeySet().isEmpty();
            story.say("the west office was holding some of them: " + westHeldSome);
            west.getLifecycleService().terminate();
            long end = System.nanoTime() + TimeUnit.SECONDS.toNanos(30);
            while (north.getCluster().getMembers().size() > 2 && System.nanoTime() < end) {
                Thread.sleep(50);
            }
            story.say("the west office goes dark, offices left: " + north.getCluster().getMembers().size());
            story.say("taxis on the board: " + northBoard.size());
        } finally {
            for (HazelcastInstance office : offices) {
                office.getLifecycleService().terminate();
            }
        }
        return story.text();
    }

    private static Config settings(String cluster) {
        Config config = new Config();
        config.setClusterName(cluster);
        config.setProperty("hazelcast.logging.type", "none");
        config.setProperty("hazelcast.phone.home.enabled", "false");
        config.setProperty("hazelcast.socket.bind.any", "false");
        config.getNetworkConfig().getInterfaces().setEnabled(true).addInterface("127.0.0.1");
        config.getNetworkConfig().setPort(15701).setPortAutoIncrement(true);
        config.getNetworkConfig().getJoin().getAutoDetectionConfig().setEnabled(false);
        config.getNetworkConfig().getJoin().getTcpIpConfig().setEnabled(true).setMembers(List.of("127.0.0.1:15701", "127.0.0.1:15702", "127.0.0.1:15703"));
        config.getMapConfig("taxis").setBackupCount(1);
        return config;
    }
}
