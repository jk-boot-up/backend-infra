package com.jk.explore.infra.kafkastreams;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Properties;
import java.util.function.BooleanSupplier;
import org.apache.kafka.clients.admin.Admin;
import org.apache.kafka.clients.admin.NewTopic;
import org.apache.kafka.clients.producer.KafkaProducer;
import org.apache.kafka.clients.producer.ProducerRecord;
import org.apache.kafka.common.serialization.StringSerializer;
import org.apache.kafka.streams.KafkaStreams;
import org.apache.kafka.streams.StoreQueryParameters;
import org.apache.kafka.streams.StreamsConfig;
import org.apache.kafka.streams.errors.InvalidStateStoreException;
import org.apache.kafka.streams.state.QueryableStoreTypes;
import org.apache.kafka.streams.state.ReadOnlyKeyValueStore;

/** The signs that show how many parking spaces are free. */
public final class CarPark {

    static final String IMAGE = "apache/kafka:4.4.0";
    private static final long NINE = java.time.Instant.parse("2030-05-06T09:00:00Z").toEpochMilli();

    private final String address;
    private final Path state;
    private final Story story = new Story();

    private CarPark(String address, Path state) {
        this.address = address;
        this.state = state;
    }

    public static void main(String[] args) throws Exception {
        System.out.print(run());
    }

    public static String run() throws Exception {
        int port = Servers.freePort();
        Path state = Files.createTempDirectory("car-park");
        try (var server = Servers.localOn(port, IMAGE, 512, 9092)
                .withEnv("KAFKA_NODE_ID", "1").withEnv("KAFKA_PROCESS_ROLES", "broker,controller")
                .withEnv("KAFKA_LISTENERS", "CLIENTS://:9092,BROKERS://:19092,CONTROLLER://:9093")
                .withEnv("KAFKA_ADVERTISED_LISTENERS", "CLIENTS://127.0.0.1:" + port + ",BROKERS://localhost:19092")
                .withEnv("KAFKA_LISTENER_SECURITY_PROTOCOL_MAP", "CLIENTS:PLAINTEXT,BROKERS:PLAINTEXT,CONTROLLER:PLAINTEXT")
                .withEnv("KAFKA_INTER_BROKER_LISTENER_NAME", "BROKERS").withEnv("KAFKA_CONTROLLER_LISTENER_NAMES", "CONTROLLER")
                .withEnv("KAFKA_CONTROLLER_QUORUM_VOTERS", "1@localhost:9093")
                .withEnv("KAFKA_OFFSETS_TOPIC_REPLICATION_FACTOR", "1").withEnv("KAFKA_TRANSACTION_STATE_LOG_REPLICATION_FACTOR", "1")
                .withEnv("KAFKA_TRANSACTION_STATE_LOG_MIN_ISR", "1").withEnv("KAFKA_GROUP_INITIAL_REBALANCE_DELAY_MS", "0")
                .withEnv("KAFKA_HEAP_OPTS", "-Xmx256m -Xms128m")
                // The events of this story carry a date in the future, which Kafka would normally refuse.
                .withEnv("KAFKA_LOG_MESSAGE_TIMESTAMP_AFTER_MAX_MS", String.valueOf(Long.MAX_VALUE))) {
            server.start();
            CarPark city = new CarPark("127.0.0.1:" + port, state);
            city.play();
            return city.story.text();
        } finally {
            deleteAll(state);
        }
    }

    private void play() throws Exception {
        try (Admin admin = Admin.create(Map.of("bootstrap.servers", address))) {
            admin.createTopics(List.of(new NewTopic(Signs.BARRIERS, 2, (short) 1), new NewTopic(Signs.TICKETS, 2, (short) 1),
                    new NewTopic(Signs.GREETINGS, 1, (short) 1))).all().get();
        }
        try (KafkaProducer<String, String> barrier = new KafkaProducer<>(Map.of("bootstrap.servers", address, "acks", "all"),
                new StringSerializer(), new StringSerializer())) {
            barrier.send(new ProducerRecord<>(Signs.TICKETS, "car-7", "Mrs. Diaz")).get();
            try (KafkaStreams signs = start("first")) {
                signs(barrier, signs);
                busy(signs);
                greet();
            }
            replaced(barrier);
        }
    }

    private void signs(KafkaProducer<String, String> barrier, KafkaStreams signs) throws Exception {
        story.moment("THE SIGN ON THE ROAD");
        for (int car = 1; car <= 8; car++) {
            send(barrier, "Old Town", car, "in", car);
        }
        send(barrier, "Old Town", 3, "out", 14);
        send(barrier, "Station", 20, "in", 15);
        send(barrier, "Old Town", 9, "in", 25);
        waitFor(() -> free(signs, "Old Town") == 2 && free(signs, "Station") == 9);
        story.say("each car park has " + Signs.SPACES + " spaces, 11 events arrive from the barriers");

        story.moment("ASKING FOR ONE NUMBER");
        story.say("Old Town, free: " + free(signs, "Old Town"));
        story.say("Station, free: " + free(signs, "Station"));
    }

    private void busy(KafkaStreams signs) throws InterruptedException {
        story.moment("WHEN IS IT BUSY?");
        List<String> windows = new ArrayList<>();
        waitFor(() -> {
            windows.clear();
            var store = signs.store(StoreQueryParameters.fromNameAndType(Signs.BUSY, QueryableStoreTypes.<String, Long>windowStore()));
            try (var found = store.fetch("Old Town", java.time.Instant.ofEpochMilli(NINE), java.time.Instant.ofEpochMilli(NINE + 3_600_000))) {
                found.forEachRemaining(w -> windows.add("from 9:" + String.format("%02d", (w.key - NINE) / 60_000) + ", cars that came in: " + w.value));
            }
            return windows.size() == 2;
        });
        windows.forEach(w -> story.say("Old Town " + w));
    }

    private void greet() throws InterruptedException {
        story.moment("SEASON TICKETS");
        Properties settings = new Properties();
        settings.put("bootstrap.servers", address);
        settings.put("group.id", "loudspeaker");
        settings.put("auto.offset.reset", "earliest");
        var text = new org.apache.kafka.common.serialization.StringDeserializer();
        try (var reader = new org.apache.kafka.clients.consumer.KafkaConsumer<>(settings, text, text)) {
            reader.subscribe(List.of(Signs.GREETINGS));
            List<String> heard = new ArrayList<>();
            waitFor(() -> {
                reader.poll(Duration.ofMillis(200)).forEach(g -> heard.add(g.value()));
                return !heard.isEmpty();
            });
            story.say("9 cars came in to Old Town, the loudspeaker greets: " + heard);
        }
    }

    private void replaced(KafkaProducer<String, String> barrier) throws Exception {
        story.moment("THE COMPUTER IS REPLACED");
        story.say("the first computer is switched off, its disk is thrown away");
        send(barrier, "Old Town", 4, "out", 31);
        story.say("one more car leaves Old Town while nobody is counting");
        try (KafkaStreams signs = start("second")) {
            waitFor(() -> free(signs, "Old Town") == 3 && free(signs, "Station") == 9);
            story.say("the new computer says, Old Town: " + free(signs, "Old Town") + ", Station: " + free(signs, "Station"));
        }
    }

    private void send(KafkaProducer<String, String> barrier, String park, int car, String way, int minute) throws Exception {
        barrier.send(new ProducerRecord<>(Signs.BARRIERS, null, NINE + minute * 60_000L, park, way + " car-" + car)).get();
    }

    private static int free(KafkaStreams signs, String park) {
        ReadOnlyKeyValueStore<String, Integer> store = signs.store(
                StoreQueryParameters.fromNameAndType(Signs.FREE, QueryableStoreTypes.keyValueStore()));
        Integer free = store.get(park);
        return free == null ? Signs.SPACES : free;
    }

    private KafkaStreams start(String computer) {
        Properties settings = new Properties();
        settings.put(StreamsConfig.APPLICATION_ID_CONFIG, "signs");
        settings.put(StreamsConfig.BOOTSTRAP_SERVERS_CONFIG, address);
        settings.put(StreamsConfig.STATE_DIR_CONFIG, state.resolve(computer).toString());
        settings.put(StreamsConfig.PROCESSING_GUARANTEE_CONFIG, StreamsConfig.EXACTLY_ONCE_V2);
        settings.put("auto.offset.reset", "earliest");
        KafkaStreams signs = new KafkaStreams(Signs.topology(), settings);
        signs.start();
        return signs;
    }

    private static void waitFor(BooleanSupplier ready) throws InterruptedException {
        long end = System.nanoTime() + Duration.ofSeconds(60).toNanos();
        while (true) {
            try {
                if (ready.getAsBoolean()) {
                    return;
                }
            } catch (InvalidStateStoreException e) {
                // still starting
            }
            if (System.nanoTime() > end) {
                throw new IllegalStateException("The signs did not reach the expected numbers in a minute");
            }
            Thread.sleep(100);
        }
    }

    private static void deleteAll(Path folder) throws IOException {
        List<Path> paths;
        try (var walk = Files.walk(folder)) {
            paths = walk.sorted(Comparator.reverseOrder()).toList();
        }
        for (Path path : paths) {
            Files.deleteIfExists(path);
        }
    }
}
