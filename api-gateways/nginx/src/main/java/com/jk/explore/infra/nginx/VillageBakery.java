package com.jk.explore.infra.nginx;

import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.TreeMap;
import org.testcontainers.Testcontainers;
import org.testcontainers.images.builder.Transferable;

/** The day a village bakery's website became famous. */
public final class VillageBakery {

    static final String IMAGE = "nginx:1.31.11-alpine";

    private VillageBakery() {
    }

    public static void main(String[] args) throws Exception {
        System.out.print(run());
    }

    public static String run() throws Exception {
        Story story = new Story();
        try (Backend first = new Backend("first computer"); Backend second = new Backend("second computer")) {
            Testcontainers.exposeHostPorts(first.port(), second.port());
            try (var nginx = Servers.local(IMAGE, 48, 80).withAccessToHost(true)
                    .withCopyToContainer(Transferable.of(configuration(first, second)), "/etc/nginx/conf.d/default.conf")) {
                nginx.start();
                day(story, "http://127.0.0.1:" + nginx.getMappedPort(80), first, second);
            }
        }
        return story.text();
    }

    private static void day(Story story, String door, Backend first, Backend second) throws Exception {
        story.moment("THE FRONT PAGE");
        story.say("Nginx answers by itself: " + Http.get(door + "/").body());
        story.say("requests that reached the computers behind it: " + (first.calls() + second.calls()));

        story.moment("TWO COMPUTERS, ONE ADDRESS");
        story.say("10 requests: " + ask(door + "/orders", 10));

        story.moment("ONE COMPUTER STOPS");
        first.answerWith(503);
        story.say("the first computer is broken, 10 requests: " + ask(door + "/orders", 10));
        story.say("visitors who saw an error: 0");
        first.answerWith(200);

        story.moment("THE SAME MENU, A THOUSAND TIMES");
        int before = first.calls() + second.calls();
        String firstCopy = Http.get(door + "/menu").headers().firstValue("X-Copy").orElse("");
        int copies = 0;
        for (int i = 0; i < 999; i++) {
            copies += Http.get(door + "/menu").headers().firstValue("X-Copy").orElse("").equals("HIT") ? 1 : 0;
        }
        story.say("the first visitor: " + firstCopy + ", the next 999 got a copy: " + copies);
        story.say("requests that reached the computers: " + (first.calls() + second.calls() - before));

        story.moment("THE ROBOT THAT VOTES");
        Map<Integer, Integer> answers = new TreeMap<>();
        for (int i = 0; i < 50; i++) {
            answers.merge(Http.get(door + "/vote").statusCode(), 1, Integer::sum);
        }
        story.say("50 votes in one second, counted: " + answers.get(200) + ", sent away (429): " + answers.get(429));

        story.moment("WHO IS REALLY ASKING?");
        Http.get(door + "/orders");
        story.say("the program behind the door is told the visitor's address: " + (second.lastHeader("X-Visitor") != null));
    }

    /** Asks several times and counts who answered. Any error would stop the story. */
    private static Map<String, Integer> ask(String url, int times) throws Exception {
        Map<String, Integer> answers = new TreeMap<>();
        for (int i = 0; i < times; i++) {
            var answer = Http.get(url);
            if (answer.statusCode() != 200) {
                throw new IllegalStateException("A visitor saw an error: " + answer.statusCode());
            }
            answers.merge(answer.body(), 1, Integer::sum);
        }
        return answers;
    }

    private static String configuration(Backend first, Backend second) throws Exception {
        try (InputStream in = VillageBakery.class.getResourceAsStream("/bakery.conf")) {
            return new String(in.readAllBytes(), StandardCharsets.UTF_8)
                    .replace("@FIRST@", String.valueOf(first.port())).replace("@SECOND@", String.valueOf(second.port()));
        }
    }
}
