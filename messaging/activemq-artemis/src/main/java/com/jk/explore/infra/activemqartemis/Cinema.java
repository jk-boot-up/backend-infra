package com.jk.explore.infra.activemqartemis;

import jakarta.jms.ConnectionFactory;
import jakarta.jms.JMSConsumer;
import jakarta.jms.JMSContext;
import jakarta.jms.Message;
import jakarta.jms.Queue;
import jakarta.jms.TextMessage;
import jakarta.jms.Topic;
import java.util.ArrayList;
import java.util.List;
import org.apache.activemq.artemis.jms.client.ActiveMQConnectionFactory;
import org.testcontainers.containers.wait.strategy.Wait;

/** An evening at a cinema that sells tickets online. */
public final class Cinema {

    static final String IMAGE = "apache/artemis:2.58.0-alpine";
    private static final long SOON = 10_000;

    private Cinema() {
    }

    public static void main(String[] args) throws Exception {
        System.out.print(run());
    }

    public static String run() throws Exception {
        Story story = new Story();
        try (var server = Servers.local(IMAGE, 448, 61616)
                .withEnv("ARTEMIS_USER", "cinema").withEnv("ARTEMIS_PASSWORD", "story-only")
                .withEnv("JAVA_ARGS_APPEND", "-Xms128m -Xmx256m -Dbrokerconfig.maxDiskUsage=100")
                .waitingFor(Wait.forLogMessage(".*Server is now (live|active).*", 1))) {
            server.start();
            try (ActiveMQConnectionFactory factory = new ActiveMQConnectionFactory(
                    "tcp://127.0.0.1:" + server.getMappedPort(61616), "cinema", "story-only")) {
                evening(story, factory);
            }
        }
        return story.text();
    }

    private static void evening(Story story, ConnectionFactory factory) throws Exception {
        try (JMSContext shop = factory.createContext()) {
            Queue printer = shop.createQueue("printer");

            story.moment("A TICKET FOR THE PRINTER");
            shop.createProducer().send(printer, "ticket for seat F7");
            story.say("the shop sends a ticket while the printer is still off");
            try (JMSContext room = factory.createContext(); JMSConsumer reader = room.createConsumer(printer)) {
                story.say("the printer is switched on and prints: " + reader.receiveBody(String.class, SOON));
            }

            story.moment("THE PRINTER JAMS");
            shop.createProducer().send(printer, "ticket for seat F8");
            try (JMSContext room = factory.createContext(JMSContext.SESSION_TRANSACTED); JMSConsumer reader = room.createConsumer(printer)) {
                Message first = reader.receive(SOON);
                story.say("first try: " + ((TextMessage) first).getText() + ", the paper jams, hand it back");
                room.rollback();
                Message second = reader.receive(SOON);
                story.say("second try: " + ((TextMessage) second).getText() + ", marked as sent before: " + second.getJMSRedelivered());
                room.commit();
                story.say("tickets waiting: " + (reader.receive(300) == null ? 0 : 1));
            }

            story.moment("ONLY WHAT MATTERS TO ME");
            Topic sales = shop.createTopic("sales");
            try (JMSContext snackBar = factory.createContext(); JMSConsumer popcorn = snackBar.createConsumer(sales, "snack = 'popcorn'")) {
                shop.createProducer().setProperty("snack", "none").send(sales, "seat A1");
                shop.createProducer().setProperty("snack", "popcorn").send(sales, "seat A2");
                shop.createProducer().setProperty("snack", "none").send(sales, "seat A3");
                story.say("three seats are sold, the snack bar hears about: " + popcorn.receiveBody(String.class, SOON));
                story.say("anything else for the snack bar: " + (popcorn.receive(300) == null ? "no" : "yes"));
            }

            story.moment("THE NEWSLETTER WAS ASLEEP");
            newsletter(factory, 0);
            shop.createProducer().send(sales, "seat B1");
            shop.createProducer().send(sales, "seat B2");
            story.say("two seats are sold while the newsletter is switched off");
            story.say("it wakes up and still hears: " + newsletter(factory, 2));

            story.moment("NOT NOW, LATER");
            Queue speaker = shop.createQueue("loudspeaker");
            // Its own context: Artemis keeps the delay for every later message sent through the same one.
            try (JMSContext office = factory.createContext()) {
                office.createProducer().setDeliveryDelay(900).send(speaker, "the film starts in ten minutes");
            }
            try (JMSContext hall = factory.createContext(); JMSConsumer loud = hall.createConsumer(speaker)) {
                story.say("the loudspeaker right now: " + (loud.receive(200) == null ? "silent" : "too early"));
                story.say("a little later: " + loud.receiveBody(String.class, SOON));
            }

            story.moment("VIPS FIRST");
            Queue door = shop.createQueue("door");
            shop.createProducer().setPriority(4).send(door, "guest");
            shop.createProducer().setPriority(4).send(door, "another guest");
            shop.createProducer().setPriority(9).send(door, "the film's star");
            try (JMSContext entrance = factory.createContext(); JMSConsumer in = entrance.createConsumer(door)) {
                List<String> order = new ArrayList<>();
                for (int i = 0; i < 3; i++) {
                    order.add(in.receiveBody(String.class, SOON));
                }
                story.say("they go in as: " + String.join(", ", order));
            }
        }
    }

    /** Joins under a fixed name, so the broker keeps messages for it while it is away. */
    private static List<String> newsletter(ConnectionFactory factory, int expected) {
        List<String> heard = new ArrayList<>();
        try (JMSContext context = factory.createContext()) {
            context.setClientID("newsletter");
            try (JMSConsumer consumer = context.createDurableConsumer(context.createTopic("sales"), "all sales")) {
                for (int i = 0; i < expected; i++) {
                    heard.add(consumer.receiveBody(String.class, SOON));
                }
            }
        }
        return heard;
    }
}
