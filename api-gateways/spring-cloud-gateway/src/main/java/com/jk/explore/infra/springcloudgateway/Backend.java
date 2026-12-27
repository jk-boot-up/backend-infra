package com.jk.explore.infra.springcloudgateway;

import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.TreeMap;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;

/** A small web server that stands for one computer behind the gateway. It counts its visitors and can be told to misbehave. */
final class Backend implements AutoCloseable {

    private final HttpServer server;
    private final AtomicInteger calls = new AtomicInteger();
    private final AtomicInteger failures = new AtomicInteger();
    private volatile int status = 200;
    private volatile long delay;
    private volatile String lastPath = "";
    private volatile Map<String, String> lastHeaders = Map.of();

    Backend(String name) throws IOException {
        server = HttpServer.create(new InetSocketAddress(InetAddress.getLoopbackAddress(), 0), 0);
        server.setExecutor(Executors.newVirtualThreadPerTaskExecutor());
        server.createContext("/", exchange -> {
            boolean health = exchange.getRequestURI().getPath().equals("/health");
            int answer = status;
            if (!health) {
                calls.incrementAndGet();
                lastPath = exchange.getRequestURI().toString();
                Map<String, String> headers = new TreeMap<>(String.CASE_INSENSITIVE_ORDER);
                exchange.getRequestHeaders().forEach((key, values) -> headers.put(key, values.getFirst()));
                lastHeaders = headers;
                if (failures.getAndUpdate(n -> Math.max(0, n - 1)) > 0) {
                    answer = 503;
                }
                pause(delay);
            }
            byte[] body = name.getBytes(StandardCharsets.UTF_8);
            exchange.getResponseHeaders().set("Content-Type", "text/plain");
            exchange.sendResponseHeaders(answer, body.length);
            try (var out = exchange.getResponseBody()) {
                out.write(body);
            }
        });
        server.start();
    }

    int port() {
        return server.getAddress().getPort();
    }

    int calls() {
        return calls.get();
    }

    String lastPath() {
        return lastPath;
    }

    String lastHeader(String name) {
        return lastHeaders.get(name);
    }

    /** From now on every answer, also to health checks, has this status. */
    void answerWith(int newStatus) {
        status = newStatus;
    }

    void failNext(int times) {
        failures.set(times);
    }

    void beSlow(long millis) {
        delay = millis;
    }

    @Override
    public void close() {
        server.stop(0);
    }

    private static void pause(long millis) {
        try {
            Thread.sleep(millis);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
