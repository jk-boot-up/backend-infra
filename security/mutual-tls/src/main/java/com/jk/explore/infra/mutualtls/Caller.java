package com.jk.explore.infra.mutualtls;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse.BodyHandlers;
import java.time.Duration;
import javax.net.ssl.SSLContext;

/** Somebody who calls the laboratory: the pharmacy, or a stranger. */
final class Caller {

    private Caller() {
    }

    static String ask(int port) throws InterruptedException {
        return ask("http", HttpClient.newBuilder(), port);
    }

    static String ask(int port, SSLContext equipment) throws InterruptedException {
        return ask("https", HttpClient.newBuilder().sslContext(equipment), port);
    }

    private static String ask(String kind, HttpClient.Builder builder, int port) throws InterruptedException {
        URI result = URI.create(kind + "://127.0.0.1:" + port + "/result");
        try (HttpClient client = builder.version(HttpClient.Version.HTTP_1_1).build()) {
            return client.send(HttpRequest.newBuilder(result).timeout(Duration.ofSeconds(10)).build(), BodyHandlers.ofString()).body();
        } catch (IOException noConversation) {
            return "no conversation";
        }
    }
}
