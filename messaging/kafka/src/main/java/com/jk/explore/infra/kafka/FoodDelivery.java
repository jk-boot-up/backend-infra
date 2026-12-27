package com.jk.explore.infra.kafka;

import java.time.Duration;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Properties;
import java.util.Set;
import java.util.TreeMap;
import org.apache.kafka.clients.admin.Admin;
import org.apache.kafka.clients.admin.NewTopic;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.apache.kafka.clients.consumer.KafkaConsumer;
import org.apache.kafka.clients.producer.KafkaProducer;
import org.apache.kafka.clients.producer.ProducerRecord;
import org.apache.kafka.common.serialization.StringDeserializer;
import org.apache.kafka.common.serialization.StringSerializer;

/** An evening at a food delivery app that writes everything down in Kafka. */
public final class FoodDelivery {

    static final String IMAGE = "apache/kafka:4.4.0";
    private static final String TOPIC = "order-events";

    private final String address;
    private final Story story = new Story();

    private FoodDelivery(String address) {
        this.address = address;
    }

    public static void main(String[] args) throws Exception {
        System.out.print(run());
    }

    public static String run() throws Exception {
        int port = Servers.freePort();
        try (var server = Servers.localOn(port, IMAGE, 512, 9092)
                .withEnv("KAFKA_NODE_ID", "1").withEnv("KAFKA_PROCESS_ROLES", "broker,controller")
                .withEnv("KAFKA_LISTENERS", "CLIENTS://:9092,BROKERS://:19092,CONTROLLER://:9093")
                .withEnv("KAFKA_ADVERTISED_LISTENERS", "CLIENTS://127.0.0.1:" + port + ",BROKERS://localhost:19092")
                .withEnv("KAFKA_LISTENER_SECURITY_PROTOCOL_MAP", "CLIENTS:PLAINTEXT,BROKERS:PLAINTEXT,CONTROLLER:PLAINTEXT")
                .withEnv("KAFKA_INTER_BROKER_LISTENER_NAME", "BROKERS").withEnv("KAFKA_CONTROLLER_LISTENER_NAMES", "CONTROLLER")
                .withEnv("KAFKA_CONTROLLER_QUORUM_VOTERS", "1@localhost:9093")
                .withEnv("KAFKA_OFFSETS_TOPIC_REPLICATION_FACTOR", "1").withEnv("KAFKA_TRANSACTION_STATE_LOG_REPLICATION_FACTOR", "1")
                .withEnv("KAFKA_TRANSACTION_STATE_LOG_MIN_ISR", "1").withEnv("KAFKA_GROUP_INITIAL_REBALANCE_DELAY_MS", "0")
                .withEnv("KAFKA_HEAP_OPTS", "-Xmx256m -Xms128m")) {
            server.start();
            FoodDelivery evening = new FoodDelivery("127.0.0.1:" + port);
            evening.play();
            return evening.story.text();
        }
    }

    private void play() throws Exception {
        try (Admin admin = Admin.create(Map.of("bootstrap.servers", address))) {
            admin.createTopics(List.of(new NewTopic(TOPIC, 3, (short) 1), new NewTopic("payments", 1, (short) 1))).all().get();
        }
        writeDown();
        everyoneReads();
        shareTheWork();
        crash();
        allOrNothing();
        newTeam();
    }

    private void writeDown() throws Exception {
        story.moment("WRITING IT DOWN");
        try (KafkaProducer<String, String> writer = writer(Map.of())) {
            for (String event : List.of("placed", "cooked", "picked up", "delivered")) {
                for (int order = 1; order <= 6; order++) {
                    writer.send(new ProducerRecord<>(TOPIC, "order " + order, event)).get();
                }
            }
        }
        story.say("6 orders with 4 events each: 24 events written, on 3 partitions");

        story.moment("THE ORDER OF THINGS");
        List<ConsumerRecord<String, String>> all = read("look", 24);
        List<String> orderFour = all.stream().filter(e -> e.key().equals("order 4")).map(ConsumerRecord::value).toList();
        long partitions = all.stream().filter(e -> e.key().equals("order 4")).map(ConsumerRecord::partition).distinct().count();
        story.say("order 4 reads: " + String.join(", ", orderFour));
        story.say("partitions that hold order 4: " + partitions);
    }

    private void everyoneReads() {
        story.moment("EVERYONE READS EVERYTHING");
        story.say("the kitchen screen reads " + read("kitchen", 24).size() + " events");
        story.say("the accountant, later, reads " + read("accountant", 24).size() + " events");
    }

    private void shareTheWork() {
        story.moment("SHARING THE WORK");
        try (KafkaConsumer<String, String> first = reader("notifications"); KafkaConsumer<String, String> second = reader("notifications")) {
            first.subscribe(List.of(TOPIC));
            second.subscribe(List.of(TOPIC));
            long end = System.nanoTime() + Duration.ofSeconds(60).toNanos();
            while (first.assignment().isEmpty() || second.assignment().isEmpty()
                    || first.assignment().size() + second.assignment().size() != 3) {
                if (System.nanoTime() > end) {
                    throw new IllegalStateException("The two readers did not share the partitions");
                }
                first.poll(Duration.ofMillis(100));
                second.poll(Duration.ofMillis(100));
            }
            Set<Object> together = new HashSet<>(first.assignment());
            boolean nothingTwice = java.util.Collections.disjoint(first.assignment(), second.assignment());
            together.addAll(second.assignment());
            story.say("two programs in one group, partitions read together: " + together.size() + ", none of them twice: " + nothingTwice);
        }
    }

    private void crash() {
        story.moment("THE CRASH");
        Map<String, Integer> messagesSent = new TreeMap<>();
        Set<String> handled = new HashSet<>();
        int careful = 0;
        List<ConsumerRecord<String, String>> beforeCrash;
        try (KafkaConsumer<String, String> texts = reader("texts")) {
            texts.subscribe(List.of(TOPIC));
            beforeCrash = collect(texts, 24);
        }
        story.say("the text message program handles " + beforeCrash.size() + " events, and stops before saving its place");
        List<ConsumerRecord<String, String>> afterCrash = read("texts", 24);
        story.say("it starts again and gets " + afterCrash.size() + " events, the same ones");

        List<ConsumerRecord<String, String>> everything = new ArrayList<>(beforeCrash);
        everything.addAll(afterCrash);
        for (ConsumerRecord<String, String> event : everything) {
            if (event.value().equals("delivered")) {
                messagesSent.merge(event.key(), 1, Integer::sum);
                careful += handled.add(event.key() + event.value()) ? 1 : 0;
            }
        }
        story.say("\"your food is here\" sent for order 1: " + messagesSent.get("order 1") + " times  <- ANNOYING");

        story.moment("DOING IT ONCE ANYWAY");
        story.say("the program remembers what it has handled, messages sent for 6 orders: " + careful);
        try (KafkaConsumer<String, String> texts = reader("texts")) {
            texts.subscribe(List.of(TOPIC));
            story.say("it saved its place this time, events waiting after the next start: " + quiet(texts));
        }
    }

    private void allOrNothing() {
        story.moment("ALL OR NOTHING");
        try (KafkaProducer<String, String> bank = writer(Map.of("transactional.id", "bank"))) {
            bank.initTransactions();
            bank.beginTransaction();
            bank.send(new ProducerRecord<>("payments", "order 7", "take 20 from the customer"));
            bank.send(new ProducerRecord<>("payments", "order 7", "give 20 to the restaurant"));
            bank.flush();
            bank.abortTransaction();
            bank.beginTransaction();
            bank.send(new ProducerRecord<>("payments", "order 8", "take 15 from the customer"));
            bank.send(new ProducerRecord<>("payments", "order 8", "give 15 to the restaurant"));
            bank.commitTransaction();
        }
        story.say("order 7 fails half way and is taken back, order 8 works");
        story.say("a careless reader sees: " + payments("read_uncommitted", 4));
        story.say("a careful reader sees:  " + payments("read_committed", 2));
    }

    private List<String> payments(String level, int count) {
        Properties settings = readerSettings("payments-" + level);
        settings.put("isolation.level", level);
        try (KafkaConsumer<String, String> reader = new KafkaConsumer<>(settings, new StringDeserializer(), new StringDeserializer())) {
            reader.subscribe(List.of("payments"));
            return collect(reader, count).stream().map(ConsumerRecord::key).toList();
        }
    }

    private void newTeam() {
        story.moment("THE NEW TEAM");
        List<ConsumerRecord<String, String>> all = read("statistics", 24);
        story.say("a team that did not exist this morning reads all " + all.size() + " events, from the first one: " + all.stream()
                .filter(e -> e.key().equals("order 1")).findFirst().orElseThrow().value());
    }

    /** Reads this many events as a group, then saves the group's place. */
    private List<ConsumerRecord<String, String>> read(String group, int count) {
        try (KafkaConsumer<String, String> reader = reader(group)) {
            reader.subscribe(List.of(TOPIC));
            List<ConsumerRecord<String, String>> events = collect(reader, count);
            reader.commitSync();
            return events;
        }
    }

    private static List<ConsumerRecord<String, String>> collect(KafkaConsumer<String, String> reader, int count) {
        List<ConsumerRecord<String, String>> events = new ArrayList<>();
        long end = System.nanoTime() + Duration.ofSeconds(60).toNanos();
        while (events.size() < count) {
            if (System.nanoTime() > end) {
                throw new IllegalStateException("Only " + events.size() + " of " + count + " events arrived");
            }
            reader.poll(Duration.ofMillis(200)).forEach(events::add);
        }
        return events;
    }

    /** Waits until the reader has its partitions, then counts what still arrives. */
    private static int quiet(KafkaConsumer<String, String> reader) {
        int arrived = 0;
        while (reader.assignment().isEmpty()) {
            arrived += reader.poll(Duration.ofMillis(200)).count();
        }
        return arrived + reader.poll(Duration.ofSeconds(1)).count();
    }

    private KafkaConsumer<String, String> reader(String group) {
        return new KafkaConsumer<>(readerSettings(group), new StringDeserializer(), new StringDeserializer());
    }

    private Properties readerSettings(String group) {
        Properties settings = new Properties();
        settings.put("bootstrap.servers", address);
        settings.put("group.id", group);
        settings.put("auto.offset.reset", "earliest");
        settings.put("enable.auto.commit", "false");
        return settings;
    }

    private KafkaProducer<String, String> writer(Map<String, String> extra) {
        Properties settings = new Properties();
        settings.put("bootstrap.servers", address);
        settings.put("acks", "all");
        settings.putAll(extra);
        return new KafkaProducer<>(settings, new StringSerializer(), new StringSerializer());
    }
}
