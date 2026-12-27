package com.jk.explore.infra.springcloudgateway;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

/** One small web client for the whole story. */
final class Http {

    private static final HttpClient CLIENT = HttpClient.newBuilder().version(HttpClient.Version.HTTP_1_1).build();

    private Http() {
    }

    /** Asks for a page. Headers are given as name, value, name, value. */
    static HttpResponse<String> get(String url, String... headers) throws IOException, InterruptedException {
        return send("GET", url, "", headers);
    }

    static HttpResponse<String> send(String method, String url, String body, String... headers) throws IOException, InterruptedException {
        HttpRequest.Builder request = HttpRequest.newBuilder(URI.create(url)).timeout(Duration.ofSeconds(30))
                .method(method, body.isEmpty() ? HttpRequest.BodyPublishers.noBody() : HttpRequest.BodyPublishers.ofString(body));
        if (headers.length > 0) {
            request.headers(headers);
        }
        return CLIENT.send(request.build(), HttpResponse.BodyHandlers.ofString());
    }

    /** Waits up to a minute until something becomes true. */
    static void waitUntil(String what, Check check) throws Exception {
        long end = System.nanoTime() + Duration.ofMinutes(1).toNanos();
        while (!check.isTrue()) {
            if (System.nanoTime() > end) {
                throw new IllegalStateException("Waited a minute, but not true: " + what);
            }
            Thread.sleep(100);
        }
    }

    /** Something that may not be true yet. */
    interface Check {
        boolean isTrue() throws Exception;
    }
}
