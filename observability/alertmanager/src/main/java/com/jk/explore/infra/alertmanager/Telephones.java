package com.jk.explore.infra.alertmanager;

import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.TreeSet;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.regex.MatchResult;
import java.util.regex.Pattern;

/** The telephones of the people who are called. Everything that rings is written down. */
final class Telephones implements AutoCloseable {

    /** One call: who was called, whether the trouble is over, and which alarms were in it. */
    record Call(String who, boolean over, List<String> alarms) {
        @Override
        public String toString() {
            return who + (over ? " hears that it is over: " : " is called about: ") + String.join(", ", alarms);
        }
    }

    private static final Pattern PLACE = Pattern.compile("\"labels\":\\{\"alertname\":\"(\\w+)\"[^}]*?\"place\":\"([^\"]+)\"");

    private final HttpServer server;
    private final List<Call> calls = new CopyOnWriteArrayList<>();

    Telephones() throws IOException {
        server = HttpServer.create(new InetSocketAddress(0), 0);
        server.createContext("/", exchange -> {
            try (exchange) {
                String who = exchange.getRequestURI().getPath().substring(1).replace('-', ' ');
                calls.add(read(who, new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8)));
                exchange.sendResponseHeaders(200, -1);
            }
        });
        server.start();
    }

    /** The message is one group: a status for all of it, and a list of alarms. */
    static Call read(String who, String message) {
        TreeSet<String> alarms = new TreeSet<>();
        PLACE.matcher(message).results().map(Telephones::name).forEach(alarms::add);
        return new Call(who, message.contains("\"status\":\"resolved\",\"alerts\""), List.copyOf(alarms));
    }

    private static String name(MatchResult alarm) {
        return alarm.group(1) + " (" + alarm.group(2) + ")";
    }

    int port() {
        return server.getAddress().getPort();
    }

    List<Call> calls() {
        return List.copyOf(calls);
    }

    void forget() {
        calls.clear();
    }

    /** Waits for the call which says that the trouble is over. */
    Call waitUntilOver() throws InterruptedException {
        for (int i = 0; i < 300; i++) {
            for (Call call : calls) {
                if (call.over()) {
                    return call;
                }
            }
            Thread.sleep(100);
        }
        throw new IllegalStateException("nobody says that it is over, only " + calls);
    }

    /** Waits until the telephone has rung so often. */
    List<Call> waitFor(int number) throws InterruptedException {
        for (int i = 0; i < 300 && calls.size() < number; i++) {
            Thread.sleep(100);
        }
        if (calls.size() < number) {
            throw new IllegalStateException("only " + calls);
        }
        return calls();
    }

    @Override
    public void close() {
        server.stop(0);
    }
}
