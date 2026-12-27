package com.jk.explore.infra.haproxy;

import java.io.IOException;
import java.io.InputStream;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.TreeMap;
import org.testcontainers.Testcontainers;
import org.testcontainers.images.builder.Transferable;

/** A day at the ticket counter of a zoo. */
public final class TicketCounter {

    static final String IMAGE = "haproxy:3.5.1-alpine";

    private TicketCounter() {
    }

    public static void main(String[] args) throws Exception {
        System.out.print(run());
    }

    public static String run() throws Exception {
        Story story = new Story();
        try (Backend one = new Backend("till 1"); Backend two = new Backend("till 2"); Backend three = new Backend("till 3");
                Backend kids = new Backend("children's window")) {
            Testcontainers.exposeHostPorts(one.port(), two.port(), three.port(), kids.port());
            String settings = read().replace("@ONE@", "" + one.port()).replace("@TWO@", "" + two.port())
                    .replace("@THREE@", "" + three.port()).replace("@KIDS@", "" + kids.port());
            try (var doorman = Servers.local(IMAGE, 64, 80, 9999).withAccessToHost(true)
                    .withCopyToContainer(Transferable.of(settings), "/usr/local/etc/haproxy/haproxy.cfg")) {
                doorman.start();
                day(story, "http://127.0.0.1:" + doorman.getMappedPort(80), doorman.getMappedPort(9999), three);
            }
        }
        return story.text();
    }

    private static void day(Story story, String door, int remote, Backend three) throws Exception {
        Http.waitUntil("all tills are open", () -> open(remote) == 3);

        story.moment("THE DOORMAN");
        story.say("9 visitors: " + visit(door + "/", 9));

        story.moment("A TILL CLOSES WITHOUT A WORD");
        three.answerWith(500);
        Http.waitUntil("the closed till is noticed", () -> open(remote) == 2);
        story.say("till 3 stops working, the doorman notices, 10 visitors: " + visit(door + "/", 10));
        three.answerWith(200);
        Http.waitUntil("the till is back", () -> open(remote) == 3);
        story.say("till 3 is back, tills open: " + open(remote));

        story.moment("\"YOU WERE AT TILL 2\"");
        String cookie = "TILL=till2";
        int same = 0;
        for (int i = 0; i < 10; i++) {
            same += Http.get(door + "/", "Cookie", cookie).body().equals("till 2") ? 1 : 0;
        }
        story.say("a family comes back 10 times, and is sent to till 2: " + same + " times");

        story.moment("CLOSING A TILL POLITELY");
        tell(remote, "set server tills/till2 state drain");
        story.say("till 2 wants to close, 10 new visitors: " + visit(door + "/", 10));
        story.say("the family with the basket may still finish at: " + Http.get(door + "/", "Cookie", cookie).body());
        tell(remote, "set server tills/till2 state ready");

        story.moment("THE CHILDREN'S DOOR");
        story.say("/children/balloons is answered by: " + Http.get(door + "/children/balloons").body());

        story.moment("PUSHING IN");
        Map<Integer, Integer> answers = new TreeMap<>();
        for (int i = 0; i < 20; i++) {
            answers.merge(Http.get(door + "/buy").statusCode(), 1, Integer::sum);
        }
        story.say("one visitor asks 20 times at once, served: " + answers.get(200) + ", sent away (429): " + answers.get(429));
        story.say("everybody else is still welcome: " + (Http.get(door + "/").statusCode() == 200));
    }

    private static Map<String, Integer> visit(String url, int times) throws Exception {
        Map<String, Integer> answers = new TreeMap<>();
        for (int i = 0; i < times; i++) {
            answers.merge(Http.get(url).body(), 1, Integer::sum);
        }
        return answers;
    }

    /** The status is the 18th column. It says "UP 1/2" while a till has failed one check but not yet two. */
    private static long open(int remote) throws IOException {
        return tell(remote, "show stat").lines().filter(l -> l.startsWith("tills,till") && l.split(",")[17].startsWith("UP")).count();
    }

    /** Sends one command to HAProxy's remote control and reads the answer. */
    private static String tell(int remote, String command) throws IOException {
        try (Socket socket = new Socket("127.0.0.1", remote)) {
            socket.getOutputStream().write((command + "\n").getBytes(StandardCharsets.UTF_8));
            socket.getOutputStream().flush();
            return new String(socket.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
        }
    }

    private static String read() throws IOException {
        try (InputStream in = TicketCounter.class.getResourceAsStream("/zoo.cfg")) {
            return new String(in.readAllBytes(), StandardCharsets.UTF_8);
        }
    }
}
