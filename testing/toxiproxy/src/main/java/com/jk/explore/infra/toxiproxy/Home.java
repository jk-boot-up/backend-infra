package com.jk.explore.infra.toxiproxy;

import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/** The institute at home. It writes down every temperature that arrives, and answers "thank you". */
final class Home implements AutoCloseable {

    private final HttpServer server;
    private final List<String> arrived = new CopyOnWriteArrayList<>();
    private final boolean looksAtNumbers;

    /** If it looks at the numbers of the reports, it does not write down the same report twice. */
    Home(boolean looksAtNumbers) throws IOException {
        this.looksAtNumbers = looksAtNumbers;
        server = HttpServer.create(new InetSocketAddress(0), 0);
        server.createContext("/report", exchange -> {
            try (exchange) {
                String report = new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
                if (!looksAtNumbers || !arrived.contains(report)) {
                    arrived.add(report);
                }
                byte[] thanks = "thank you".getBytes(StandardCharsets.UTF_8);
                exchange.sendResponseHeaders(200, thanks.length);
                exchange.getResponseBody().write(thanks);
            }
        });
        server.start();
    }

    int port() {
        return server.getAddress().getPort();
    }

    List<String> arrived() {
        return arrived;
    }

    @Override
    public void close() {
        server.stop(0);
    }
}
