package com.jk.explore.infra.kong;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.TreeMap;
import org.testcontainers.Testcontainers;
import org.testcontainers.containers.wait.strategy.Wait;
import org.testcontainers.images.builder.Transferable;

/** A small company that sells weather data. */
public final class WeatherSeller {

    static final String IMAGE = "kong:3.9.5";
    private static final String SAILOR = "story-sailor";
    private static final String AIRPORT = "story-airport";

    private WeatherSeller() {
    }

    public static void main(String[] args) throws Exception {
        System.out.print(run());
    }

    public static String run() throws Exception {
        Story story = new Story();
        try (Backend weather = new Backend("sunny")) {
            Testcontainers.exposeHostPorts(weather.port());
            try (var kong = Servers.local(IMAGE, 400, 8000, 8100).withAccessToHost(true)
                    .withEnv("KONG_DATABASE", "off").withEnv("KONG_DECLARATIVE_CONFIG", "/kong/weather.yaml")
                    .withEnv("KONG_NGINX_WORKER_PROCESSES", "1").withEnv("KONG_STATUS_LISTEN", "0.0.0.0:8100").withEnv("KONG_ANONYMOUS_REPORTS", "off")
                    .withCopyToContainer(Transferable.of(read().replace("@PORT@", "" + weather.port())), "/kong/weather.yaml")
                    .waitingFor(Wait.forHttp("/status/ready").forPort(8100))) {
                kong.start();
                day(story, "http://127.0.0.1:" + kong.getMappedPort(8000), weather);
            }
        }
        return story.text();
    }

    private static void day(Story story, String shop, Backend weather) throws Exception {
        story.moment("NO KEY, NO WEATHER");
        story.say("no key: " + Http.get(shop + "/forecast").statusCode());
        story.say("a made-up key: " + Http.get(shop + "/forecast", "apikey", "let-me-in").statusCode());
        story.say("the sailor's key: " + Http.get(shop + "/forecast", "apikey", SAILOR).body());

        story.moment("WHO IS ASKING?");
        story.say("the weather program is told: " + weather.lastHeader("X-Consumer-Username"));
        story.say("it never sees the key: " + (weather.lastHeader("apikey") == null));

        story.moment("FREE AND PAID");
        story.say("the sailor asks 10 more times: " + ask(shop + "/forecast", SAILOR, 10));
        story.say("the airport asks 100 times: " + ask(shop + "/forecast", AIRPORT, 100));

        story.moment("ONLY FOR THE AIRPORT");
        story.say("the sailor asks for storm warnings: " + Http.get(shop + "/storms", "apikey", SAILOR).statusCode());
        story.say("the airport asks for storm warnings: " + Http.get(shop + "/storms", "apikey", AIRPORT).statusCode());

        story.moment("THE SAME QUESTION AGAIN");
        int before = weather.calls();
        ask(shop + "/today", AIRPORT, 50);
        story.say("the airport asks 50 times for today, questions that reached the program: " + (weather.calls() - before));

        story.moment("A SMALL REPAIR ON THE WAY");
        Http.get(shop + "/forecast", "apikey", AIRPORT);
        story.say("Kong adds the units the program expects: " + weather.lastHeader("X-Units"));
    }

    private static String ask(String url, String key, int times) throws Exception {
        Map<Integer, Integer> answers = new TreeMap<>();
        for (int i = 0; i < times; i++) {
            answers.merge(Http.get(url, "apikey", key).statusCode(), 1, Integer::sum);
        }
        return "answered " + answers.getOrDefault(200, 0) + ", over the limit (429) " + answers.getOrDefault(429, 0);
    }

    private static String read() throws IOException {
        try (InputStream in = WeatherSeller.class.getResourceAsStream("/weather.yaml")) {
            return new String(in.readAllBytes(), StandardCharsets.UTF_8);
        }
    }
}
