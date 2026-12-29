package com.jk.explore.infra.wiremock;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.net.http.HttpResponse.BodyHandlers;
import java.time.Duration;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Asks the harbour office when the water is high. It does not matter whether the real office answers, or a stand-in. */
final class TideOffice implements AutoCloseable {

    private static final Pattern HIGH = Pattern.compile("\"high\"\\s*:\\s*\"(\\d\\d:\\d\\d)\"");
    private static final Duration PATIENCE = Duration.ofSeconds(2);
    private static final int TRIES = 3;

    private final HttpClient http = HttpClient.newBuilder().version(HttpClient.Version.HTTP_1_1).connectTimeout(PATIENCE).build();
    private final String address;

    TideOffice(String address) {
        this.address = address;
    }

    /** The time of high water, or nothing if the office does not give a useful answer after a few tries. */
    Optional<String> highWater(String day) throws InterruptedException {
        for (int i = 0; i < TRIES; i++) {
            Optional<String> answer = askOnce(day);
            if (answer.isPresent()) {
                return answer;
            }
        }
        return Optional.empty();
    }

    private Optional<String> askOnce(String day) throws InterruptedException {
        HttpRequest question = HttpRequest.newBuilder(URI.create(address + "/tide?day=" + day))
                .header("X-School", "Little Sail").timeout(PATIENCE).build();
        try {
            HttpResponse<String> answer = http.send(question, BodyHandlers.ofString());
            Matcher high = HIGH.matcher(answer.body());
            return answer.statusCode() == 200 && high.find() ? Optional.of(high.group(1)) : Optional.empty();
        } catch (IOException noUsefulAnswer) {
            return Optional.empty();
        }
    }

    @Override
    public void close() {
        http.shutdownNow();
    }
}
