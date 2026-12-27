package com.jk.explore.infra.pulsar;

import java.time.Duration;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.TimeUnit;
import org.apache.pulsar.client.api.Consumer;
import org.apache.pulsar.client.api.ConsumerBuilder;
import org.apache.pulsar.client.api.DeadLetterPolicy;
import org.apache.pulsar.client.api.Message;
import org.apache.pulsar.client.api.MessageId;
import org.apache.pulsar.client.api.Producer;
import org.apache.pulsar.client.api.PulsarClient;
import org.apache.pulsar.client.api.PulsarClientException;
import org.apache.pulsar.client.api.Schema;
import org.apache.pulsar.client.api.SubscriptionInitialPosition;
import org.apache.pulsar.client.api.SubscriptionType;
import org.testcontainers.containers.wait.strategy.Wait;

/** A day at an animal clinic. */
public final class PetClinic {

    static final String IMAGE = "apachepulsar/pulsar:5.0.2";
    private static final int SOON = 15;

    private PetClinic() {
    }

    public static void main(String[] args) throws Exception {
        System.out.print(run());
    }

    public static String run() throws Exception {
        Story story = new Story();
        int port = Servers.freePort();
        try (var server = Servers.localOn(port, IMAGE, 1000, port)
                // The server tells its clients its own port, so it must be the same inside and outside the container.
                .withEnv("brokerServicePort", String.valueOf(port))
                .withEnv("PULSAR_MEM", "-Xms128m -Xmx384m -XX:MaxDirectMemorySize=256m")
                .withCommand("sh", "-c", "bin/apply-config-from-env.py conf/standalone.conf"
                        + " && exec bin/pulsar standalone --no-functions-worker --no-stream-storage --advertised-address 127.0.0.1")
                .waitingFor(Wait.forLogMessage(".*Created namespace.*public/default.*", 1)
                        .withStartupTimeout(Duration.ofMinutes(2)))) {
            server.start();
            try (PulsarClient clinic = PulsarClient.builder().serviceUrl("pulsar://127.0.0.1:" + port).build()) {
                day(story, clinic);
            }
        }
        return story.text();
    }

    private static void day(Story story, PulsarClient clinic) throws Exception {
        story.moment("THE WAITING ROOM SCREEN");
        try (Consumer<String> screen = reader(clinic, "arrivals", "screen", SubscriptionType.Exclusive).subscribe();
                Producer<String> door = clinic.newProducer(Schema.STRING).topic("arrivals").create()) {
            for (String animal : List.of("dog Rufus", "cat Minka", "parrot Coco")) {
                door.send(animal);
            }
            story.say("shown in order: " + String.join(", ", takeAll(screen, 3)));
            try {
                reader(clinic, "arrivals", "screen", SubscriptionType.Exclusive).subscribe().close();
            } catch (PulsarClientException e) {
                story.say("a second screen wants the same place: REFUSED");
            }

            story.moment("WHAT HAPPENED THIS MORNING?");
            screen.seek(MessageId.earliest);
            story.say("the screen goes back to the start: " + String.join(", ", takeAll(screen, 3)));
        }

        story.moment("THREE VETS SHARE THE WORK");
        List<Consumer<String>> vets = new ArrayList<>();
        for (int i = 0; i < 3; i++) {
            vets.add(reader(clinic, "treatments", "vets", SubscriptionType.Shared).receiverQueueSize(1).subscribe());
        }
        send(clinic, "treatments", 30);
        Map<Integer, List<Message<String>>> done = share(vets, 30);
        story.say("30 treatments, done by three vets together: " + done.values().stream().mapToInt(List::size).sum());
        story.say("every vet had some: " + (done.size() == 3));
        close(vets);

        story.moment("THE SAME NURSE FOR EACH ANIMAL");
        List<Consumer<String>> nurses = new ArrayList<>();
        for (int i = 0; i < 3; i++) {
            nurses.add(reader(clinic, "care", "nurses", SubscriptionType.Key_Shared).subscribe());
        }
        send(clinic, "care", 30);
        Map<String, Set<Integer>> nursesOf = new HashMap<>();
        share(nurses, 30).forEach((nurse, messages) ->
                messages.forEach(m -> nursesOf.computeIfAbsent(m.getKey(), k -> new HashSet<>()).add(nurse)));
        story.say("30 visits to " + nursesOf.size() + " animals, animals that met more than one nurse: "
                + nursesOf.values().stream().filter(n -> n.size() > 1).count());
        close(nurses);

        handBack(story, clinic);
        later(story, clinic);
    }

    private static void handBack(Story story, PulsarClient clinic) throws Exception {
        story.moment("\"I CANNOT DO THIS ONE\"");
        try (Consumer<String> strange = reader(clinic, "unsolved", "chief", SubscriptionType.Shared).subscribe();
                Consumer<String> vet = reader(clinic, "cases", "vet", SubscriptionType.Shared)
                        .negativeAckRedeliveryDelay(200, TimeUnit.MILLISECONDS)
                        .deadLetterPolicy(DeadLetterPolicy.builder().maxRedeliverCount(2).deadLetterTopic("unsolved").build()).subscribe();
                Producer<String> desk = clinic.newProducer(Schema.STRING).topic("cases").create()) {
            for (String animal : List.of("dog with a cold", "dragon with a cough", "cat with a splinter")) {
                desk.send(animal);
            }
            int solved = 0;
            int dragons = 0;
            Message<String> next;
            while ((next = vet.receive(2, TimeUnit.SECONDS)) != null) {
                if (next.getValue().startsWith("dragon")) {
                    dragons++;
                    vet.negativeAcknowledge(next);
                } else {
                    solved++;
                    vet.acknowledge(next);
                }
            }
            story.say("treated once and done: " + solved);
            story.say("times the dragon was handed back: " + dragons);

            story.moment("A CASE NOBODY CAN SOLVE");
            story.say("on the chief's desk: " + String.join(", ", takeAll(strange, 1)));
        }
    }

    private static void later(Story story, PulsarClient clinic) throws Exception {
        story.moment("A REMINDER FOR LATER");
        try (Consumer<String> phone = reader(clinic, "reminders", "phone", SubscriptionType.Shared).subscribe();
                Producer<String> desk = clinic.newProducer(Schema.STRING).topic("reminders").create()) {
            desk.newMessage().value("Minka needs her second pill").deliverAfter(2, TimeUnit.SECONDS).send();
            story.say("the phone right now: " + (phone.receive(500, TimeUnit.MILLISECONDS) == null ? "silent" : "too early"));
            story.say("a little later: " + String.join(", ", takeAll(phone, 1)));
        }
    }

    private static ConsumerBuilder<String> reader(PulsarClient clinic, String topic, String name, SubscriptionType type) {
        return clinic.newConsumer(Schema.STRING).topic(topic).subscriptionName(name).subscriptionType(type)
                .subscriptionInitialPosition(SubscriptionInitialPosition.Earliest);
    }

    private static void send(PulsarClient clinic, String topic, int count) throws PulsarClientException {
        try (Producer<String> desk = clinic.newProducer(Schema.STRING).topic(topic).enableBatching(false).create()) {
            for (int i = 0; i < count; i++) {
                desk.newMessage().key("animal " + i % 6).value("visit " + i).send();
            }
        }
    }

    /** Lets each reader take one message in turn until all have been handled. */
    private static Map<Integer, List<Message<String>>> share(List<Consumer<String>> readers, int count) throws PulsarClientException {
        Map<Integer, List<Message<String>>> taken = new HashMap<>();
        int total = 0;
        long end = System.nanoTime() + TimeUnit.SECONDS.toNanos(40);
        while (total < count && System.nanoTime() < end) {
            for (int i = 0; i < readers.size(); i++) {
                Message<String> message = readers.get(i).receive(50, TimeUnit.MILLISECONDS);
                if (message != null) {
                    readers.get(i).acknowledge(message);
                    taken.computeIfAbsent(i, k -> new ArrayList<>()).add(message);
                    total++;
                }
            }
        }
        return taken;
    }

    private static List<String> takeAll(Consumer<String> reader, int count) throws PulsarClientException {
        List<String> values = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            Message<String> message = reader.receive(SOON, TimeUnit.SECONDS);
            if (message == null) {
                throw new IllegalStateException("Only " + values + " arrived");
            }
            reader.acknowledge(message);
            values.add(message.getValue());
        }
        return values;
    }

    private static void close(List<Consumer<String>> readers) throws PulsarClientException {
        for (Consumer<String> reader : readers) {
            reader.close();
        }
    }
}
