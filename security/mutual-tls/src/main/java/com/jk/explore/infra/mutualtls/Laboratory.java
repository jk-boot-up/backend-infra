package com.jk.explore.infra.mutualtls;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import com.sun.net.httpserver.HttpsConfigurator;
import com.sun.net.httpserver.HttpsExchange;
import com.sun.net.httpserver.HttpsParameters;
import com.sun.net.httpserver.HttpsServer;
import java.io.IOException;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.Set;
import javax.net.ssl.SSLContext;
import javax.net.ssl.SSLParameters;
import javax.net.ssl.SSLPeerUnverifiedException;

/** The laboratory knows the results of blood tests, and gives them out over the network. */
final class Laboratory implements AutoCloseable {

    static final String RESULT = "blood test of Mr Lind: all fine";

    private final HttpServer server;
    private final Set<String> mayRead;

    /** Without any protection. */
    Laboratory() throws IOException {
        server = HttpServer.create(address(), 0);
        mayRead = null;
        start();
    }

    /** With encryption. If a guest list is given, everybody has to show a pass, and has to be on the list. */
    Laboratory(SSLContext equipment, Set<String> mayRead) throws IOException {
        this.mayRead = mayRead;
        HttpsServer secure = HttpsServer.create(address(), 0);
        secure.setHttpsConfigurator(new HttpsConfigurator(equipment) {
            @Override
            public void configure(HttpsParameters parameters) {
                SSLParameters rules = getSSLContext().getDefaultSSLParameters();
                rules.setNeedClientAuth(mayRead != null);
                parameters.setSSLParameters(rules);
            }
        });
        server = secure;
        start();
    }

    private static InetSocketAddress address() {
        return new InetSocketAddress(InetAddress.getLoopbackAddress(), 0);
    }

    private void start() {
        server.createContext("/result", this::answer);
        server.start();
    }

    private void answer(HttpExchange exchange) throws IOException {
        try (exchange) {
            boolean allowed = mayRead == null || mayRead.contains(guest((HttpsExchange) exchange));
            byte[] text = (allowed ? RESULT : "not for you").getBytes(StandardCharsets.UTF_8);
            exchange.sendResponseHeaders(allowed ? 200 : 403, text.length);
            exchange.getResponseBody().write(text);
        }
    }

    private static String guest(HttpsExchange exchange) throws SSLPeerUnverifiedException {
        return exchange.getSSLSession().getPeerPrincipal().getName().replace("CN=", "");
    }

    int port() {
        return server.getAddress().getPort();
    }

    @Override
    public void close() {
        server.stop(0);
    }
}
