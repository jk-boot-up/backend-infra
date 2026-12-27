package com.jk.explore.infra.nats;

import io.nats.client.Connection;
import io.nats.client.Dispatcher;
import io.nats.client.JetStream;
import io.nats.client.JetStreamSubscription;
import io.nats.client.KeyValue;
import io.nats.client.Message;
import io.nats.client.Nats;
import io.nats.client.Options;
import io.nats.client.PullSubscribeOptions;
import io.nats.client.Subscription;
import io.nats.client.api.AckPolicy;
import io.nats.client.api.ConsumerConfiguration;
import io.nats.client.api.KeyValueConfiguration;
import io.nats.client.api.StorageType;
import io.nats.client.api.StreamConfiguration;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import org.testcontainers.containers.wait.strategy.Wait;

/** A day on a farm where everything talks to everything. */
public final class SmartFarm {

    static final String IMAGE = "nats:2.15.4-alpine";
    private static final Duration SOON = Duration.ofSeconds(10);

    private SmartFarm() {
    }

    public static void main(String[] args) throws Exception {
        System.out.print(run());
    }

    public static String run() throws Exception {
        Story story = new Story();
        try (var server = Servers.local(IMAGE, 64, 4222).withCommand("--jetstream", "--store_dir", "/data")
                .waitingFor(Wait.forLogMessage(".*Server is ready.*", 1))) {
            server.start();
            Options options = new Options.Builder().server("nats://127.0.0.1:" + server.getMappedPort(4222))
                    .errorListener(new io.nats.client.ErrorListener() { }).build();
            try (Connection farm = Nats.connect(options)) {
                plain(story, farm);
                stored(story, farm);
                gate(story, farm);
            }
        }
        return story.text();
    }

    private static void plain(Story story, Connection farm) throws Exception {
        story.moment("LISTENING TO THE FIELDS");
        Subscription everyTemperature = farm.subscribe("farm.*.temperature");
        Subscription allOfNorth = farm.subscribe("farm.north.>");
        farm.flush(SOON);
        farm.publish("farm.north.temperature", bytes("21"));
        farm.publish("farm.south.temperature", bytes("24"));
        farm.publish("farm.north.rain.today", bytes("3"));
        story.say("every temperature: " + hear(everyTemperature, 2));
        story.say("everything in the north: " + hear(allOfNorth, 2));

        story.moment("ASKING A PUMP");
        Dispatcher pump = farm.createDispatcher(question -> farm.publish(question.getReplyTo(), bytes("60 percent full")));
        pump.subscribe("pump.level");
        farm.flush(SOON);
        story.say("how full is the tank? " + text(farm.request("pump.level", bytes(""), SOON)));

        story.moment("THREE HELPERS, ONE BELL");
        AtomicInteger answered = new AtomicInteger();
        CountDownLatch all = new CountDownLatch(30);
        for (int helper = 0; helper < 3; helper++) {
            farm.createDispatcher(bell -> {
                answered.incrementAndGet();
                all.countDown();
            }).subscribe("bell", "helpers");
        }
        farm.flush(SOON);
        for (int ring = 0; ring < 30; ring++) {
            farm.publish("bell", bytes("ring"));
        }
        all.await(10, TimeUnit.SECONDS);
        Thread.sleep(200);
        story.say("the bell rings 30 times, answers from the three helpers together: " + answered.get());

        story.moment("NOBODY WAS LISTENING");
        farm.publish("orders", bytes("feed the chickens"));
        farm.flush(SOON);
        Subscription late = farm.subscribe("orders");
        farm.flush(SOON);
        story.say("\"feed the chickens\" is said into an empty barn");
        story.say("a helper walks in a moment later and hears: " + (late.nextMessage(Duration.ofMillis(300)) == null ? "nothing" : "it"));
    }

    private static void stored(Story story, Connection farm) throws Exception {
        story.moment("THE DIARY");
        farm.jetStreamManagement().addStream(StreamConfiguration.builder().name("DIARY").subjects("diary.>")
                .storageType(StorageType.File).build());
        JetStream diary = farm.jetStream();
        for (String note : List.of("fox seen", "fence broken", "eggs collected")) {
            diary.publish("diary.today", bytes(note));
        }
        story.say("three notes are written while the farmer is away");
        JetStreamSubscription farmer = diary.subscribe("diary.>");
        story.say("the farmer comes back and reads: " + hear(farmer, 3));

        story.moment("HANDLING EACH JOB ONCE");
        JetStreamSubscription worker = diary.subscribe("diary.>", PullSubscribeOptions.builder().durable("worker")
                .configuration(ConsumerConfiguration.builder().ackPolicy(AckPolicy.Explicit).ackWait(Duration.ofSeconds(1)).build()).build());
        List<Message> jobs = worker.fetch(3, SOON);
        jobs.get(0).ackSync(SOON);
        jobs.get(2).ackSync(SOON);
        story.say("a worker takes 3 jobs, and confirms the first and the third");
        Thread.sleep(1300);
        List<String> again = new ArrayList<>();
        for (Message job : worker.fetch(3, Duration.ofSeconds(1))) {
            again.add(text(job));
            job.ackSync(SOON);
        }
        story.say("what comes again: " + again);
        story.say("jobs left after that: " + worker.fetch(3, Duration.ofMillis(500)).size());
    }

    private static void gate(Story story, Connection farm) throws Exception {
        story.moment("THE GATE'S LAST STATE");
        farm.keyValueManagement().create(KeyValueConfiguration.builder().name("gates").maxHistoryPerKey(5).build());
        KeyValue gates = farm.keyValue("gates");
        gates.put("north", "open");
        gates.put("north", "closed");
        gates.put("north", "open");
        story.say("the north gate is now: " + gates.get("north").getValueAsString());
        story.say("and before that: " + gates.history("north").stream().map(entry -> entry.getValueAsString()).toList());
    }

    private static List<String> hear(Subscription subscription, int count) throws InterruptedException {
        List<String> heard = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            Message message = subscription.nextMessage(SOON);
            if (message == null) {
                throw new IllegalStateException("Heard only " + heard);
            }
            message.ack();
            heard.add(text(message));
        }
        return heard;
    }

    private static String text(Message message) {
        return new String(message.getData(), StandardCharsets.UTF_8);
    }

    private static byte[] bytes(String text) {
        return text.getBytes(StandardCharsets.UTF_8);
    }
}
