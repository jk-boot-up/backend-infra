package com.jk.explore.infra.rabbitmq;

import com.rabbitmq.client.AMQP;
import com.rabbitmq.client.BuiltinExchangeType;
import com.rabbitmq.client.Channel;
import com.rabbitmq.client.Connection;
import com.rabbitmq.client.ConnectionFactory;
import com.rabbitmq.client.GetResponse;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;
import org.testcontainers.containers.wait.strategy.Wait;

/** One night at a city's emergency desk. */
public final class EmergencyDesk {

    static final String IMAGE = "rabbitmq:4.4.2-alpine";
    private static final int MOST_TRIES = 3;

    private EmergencyDesk() {
    }

    public static void main(String[] args) throws Exception {
        System.out.print(run());
    }

    public static String run() throws Exception {
        Story story = new Story();
        try (var server = Servers.local(IMAGE, 256, 5672).waitingFor(Wait.forLogMessage(".*Server startup complete.*", 1))) {
            server.start();
            ConnectionFactory factory = new ConnectionFactory();
            factory.setHost("127.0.0.1");
            factory.setPort(server.getMappedPort(5672));
            try (Connection connection = factory.newConnection(); Channel desk = connection.createChannel()) {
                rightBox(story, desk);
                everybody(story, desk);
                crews(story, connection, desk);
                nobody(story, desk);
                confirmed(story, desk);
            }
        }
        return story.text();
    }

    private static void rightBox(Story story, Channel desk) throws Exception {
        story.moment("THE RIGHT BOX");
        desk.exchangeDeclare("calls", BuiltinExchangeType.TOPIC, true);
        for (String box : List.of("fire", "ambulance", "north office")) {
            desk.queueDeclare(box, true, false, false, null);
        }
        desk.queueBind("fire", "calls", "fire.*");
        desk.queueBind("ambulance", "calls", "medical.*");
        desk.queueBind("north office", "calls", "*.north");
        send(desk, "calls", "fire.south", "smoke in a kitchen");
        send(desk, "calls", "medical.north", "a broken leg");
        story.say("fire.south, \"smoke in a kitchen\", and medical.north, \"a broken leg\"");
        for (String box : List.of("fire", "ambulance", "north office")) {
            story.say("  box " + box + ": " + take(desk, box));
        }
    }

    private static void everybody(Story story, Channel desk) throws Exception {
        story.moment("EVERYBODY LISTEN");
        desk.exchangeDeclare("announcements", BuiltinExchangeType.FANOUT, true);
        for (String box : List.of("fire", "ambulance", "north office")) {
            desk.queueBind(box, "announcements", "");
        }
        send(desk, "announcements", "", "storm warning");
        int heard = 0;
        for (String box : List.of("fire", "ambulance", "north office")) {
            heard += take(desk, box).equals("storm warning") ? 1 : 0;
        }
        story.say("\"storm warning\" sent once, boxes that got it: " + heard);
    }

    private static void crews(Story story, Connection connection, Channel desk) throws Exception {
        story.moment("TWO CREWS, ONE QUEUE");
        desk.queueDeclare("jobs", true, false, false, null);
        BlockingQueue<String> started = new LinkedBlockingQueue<>();
        Channel red = connection.createChannel();
        Channel blue = connection.createChannel();
        work(red, "red", started);
        work(blue, "blue", started);
        for (int job = 1; job <= 3; job++) {
            send(desk, "", "jobs", "job " + job);
        }
        List<String> first = java.util.stream.Stream.of(next(started), next(started)).sorted().toList();
        story.say("three jobs arrive, each crew takes one: " + crewsOf(first));
        story.say("the third job waits until somebody is finished: " + (started.poll(400, TimeUnit.MILLISECONDS) == null));

        story.moment("THE COMPUTER STOPS");
        String lost = first.stream().filter(s -> s.startsWith("red")).findFirst().orElseThrow().substring(4);
        red.abort();
        story.say("the red crew's computer stops in the middle of its job");
        blue.basicAck(1, false);
        String second = next(started).substring(5);
        blue.basicAck(2, false);
        String third = next(started).substring(5);
        blue.basicAck(3, false);
        story.say("the blue crew also gets the unfinished job: " + (second.equals(lost) || third.equals(lost)));
        blue.close();
        story.say("jobs left: " + desk.messageCount("jobs"));
    }

    /** One job at a time, and a job counts as finished only when the crew says so. */
    private static void work(Channel channel, String crew, BlockingQueue<String> started) throws IOException {
        channel.basicQos(1);
        channel.basicConsume("jobs", false,
                (tag, message) -> started.add(crew + " " + new String(message.getBody(), StandardCharsets.UTF_8)), tag -> { });
    }

    private static String crewsOf(List<String> jobs) {
        return String.join(" and ", jobs.stream().map(j -> j.split(" ")[0]).sorted().toList());
    }

    private static String next(BlockingQueue<String> started) throws InterruptedException {
        String job = started.poll(20, TimeUnit.SECONDS);
        if (job == null) {
            throw new IllegalStateException("No job arrived");
        }
        return job;
    }

    private static void nobody(Story story, Channel desk) throws Exception {
        story.moment("A CALL NOBODY CAN HANDLE");
        desk.queueDeclare("supervisor", true, false, false, null);
        desk.queueDeclare("hard calls", true, false, false,
                Map.of("x-dead-letter-exchange", "", "x-dead-letter-routing-key", "supervisor"));
        send(desk, "", "hard calls", "a caller speaks an unknown language");
        int tries = 0;
        while (tries < MOST_TRIES) {
            GetResponse call = desk.basicGet("hard calls", false);
            if (call == null) {
                Thread.sleep(20);
                continue;
            }
            tries++;
            boolean tryAgain = tries < MOST_TRIES;
            desk.basicNack(call.getEnvelope().getDeliveryTag(), false, tryAgain);
        }
        story.say("handed back after each try, given up after " + tries + " tries");
        story.say("on the supervisor's desk: " + take(desk, "supervisor"));
    }

    private static void confirmed(Story story, Channel desk) throws Exception {
        story.moment("IS IT SAFE?");
        desk.confirmSelect();
        send(desk, "calls", "fire.north", "a cat in a tree");
        story.say("RabbitMQ confirms that it has the call: " + desk.waitForConfirms(10_000));

        story.moment("THE WRONG ADDRESS");
        BlockingQueue<String> returned = new LinkedBlockingQueue<>();
        desk.addReturnListener(back -> returned.add(back.getRoutingKey()));
        desk.basicPublish("calls", "pizza.south", true, null, "two margheritas".getBytes(StandardCharsets.UTF_8));
        story.say("\"two margheritas\" for " + next(returned) + ": no such box, back to the sender");
    }

    private static void send(Channel desk, String exchange, String address, String text) throws IOException {
        AMQP.BasicProperties keepOnDisk = new AMQP.BasicProperties.Builder().deliveryMode(2).build();
        desk.basicPublish(exchange, address, keepOnDisk, text.getBytes(StandardCharsets.UTF_8));
    }

    private static String take(Channel desk, String box) throws Exception {
        for (int attempt = 0; attempt < 100; attempt++) {
            GetResponse message = desk.basicGet(box, true);
            if (message != null) {
                return new String(message.getBody(), StandardCharsets.UTF_8);
            }
            Thread.sleep(20);
        }
        return "(empty)";
    }
}
