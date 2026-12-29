package com.jk.explore.infra.alertmanager;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpRequest.BodyPublishers;
import java.net.http.HttpResponse;
import java.net.http.HttpResponse.BodyHandlers;
import java.time.Instant;
import java.time.temporal.ChronoUnit;

/** Reports alarms, the way Prometheus does it. The pool, the place and the danger are labels on every alarm. */
final class Alarms implements AutoCloseable {

    private final HttpClient http = HttpClient.newHttpClient();
    private final String address;

    Alarms(String address) {
        this.address = address;
    }

    void ring(String name, String pool, String place, String severity) throws IOException, InterruptedException {
        send(name, pool, place, severity, Instant.now(), Instant.now().plus(10, ChronoUnit.MINUTES));
    }

    /** An alarm is over as soon as its end is reached. */
    void over(String name, String pool, String place, String severity) throws IOException, InterruptedException {
        send(name, pool, place, severity, Instant.now().minusSeconds(1), Instant.now());
    }

    private void send(String name, String pool, String place, String severity, Instant start, Instant end) throws IOException, InterruptedException {
        post("/api/v2/alerts", """
                [{"labels": {"alertname": "%s", "pool": "%s", "place": "%s", "severity": "%s"}, "startsAt": "%s", "endsAt": "%s"}]"""
                .formatted(name, pool, place, severity, start, end));
    }

    /** A silence: for an hour, nobody is called about this pool. */
    void silence(String pool, String who, String why) throws IOException, InterruptedException {
        post("/api/v2/silences", """
                {"matchers": [{"name": "pool", "value": "%s", "isRegex": false, "isEqual": true}],
                 "startsAt": "%s", "endsAt": "%s", "createdBy": "%s", "comment": "%s"}"""
                .formatted(pool, Instant.now(), Instant.now().plus(1, ChronoUnit.HOURS), who, why));
    }

    private void post(String path, String body) throws IOException, InterruptedException {
        HttpResponse<String> answer = http.send(HttpRequest.newBuilder(URI.create(address + path)).header("Content-Type", "application/json")
                .POST(BodyPublishers.ofString(body)).build(), BodyHandlers.ofString());
        if (answer.statusCode() != 200) {
            throw new IllegalStateException(answer.statusCode() + " " + answer.body());
        }
    }

    @Override
    public void close() {
        http.close();
    }
}
