package com.jk.explore.infra.opentelemetry;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/** Somebody who receives the news from the Collector and writes everything down. */
final class Listener implements AutoCloseable {

    private final HttpServer server;
    private final List<JsonNode> spans = new CopyOnWriteArrayList<>();
    private final List<JsonNode> metrics = new CopyOnWriteArrayList<>();
    private final List<JsonNode> logs = new CopyOnWriteArrayList<>();

    Listener() throws IOException {
        ObjectMapper json = new ObjectMapper();
        server = HttpServer.create(new InetSocketAddress(InetAddress.getLoopbackAddress(), 0), 0);
        server.createContext("/", exchange -> {
            JsonNode news = json.readTree(exchange.getRequestBody());
            news.findValues("spans").forEach(list -> list.forEach(spans::add));
            news.findValues("metrics").forEach(list -> list.forEach(metrics::add));
            news.findValues("logRecords").forEach(list -> list.forEach(logs::add));
            exchange.getResponseHeaders().set("Content-Type", "application/json");
            exchange.sendResponseHeaders(200, 2);
            try (var out = exchange.getResponseBody()) {
                out.write(new byte[] {'{', '}'});
            }
        });
        server.start();
    }

    int port() {
        return server.getAddress().getPort();
    }

    List<JsonNode> spans() {
        return spans;
    }

    List<JsonNode> metrics() {
        return metrics;
    }

    List<JsonNode> logs() {
        return logs;
    }

    @Override
    public void close() {
        server.stop(0);
    }
}
