package com.jk.explore.infra.k6;

import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Semaphore;
import java.util.concurrent.atomic.AtomicInteger;

/** The server under test: a kiosk with a few sellers. Each order keeps one seller busy for 50 milliseconds. */
final class Kiosk implements AutoCloseable {

    private static final long ONE_ORDER = 50;
    private static final long COFFEE_MACHINE = 600;

    private final HttpServer server;
    private final ExecutorService counter = Executors.newVirtualThreadPerTaskExecutor();
    private final Semaphore sellers;
    private final AtomicInteger orders = new AtomicInteger();

    /** With a slow machine, every tenth customer wants coffee and waits much longer, without keeping a seller busy. */
    Kiosk(int sellers, boolean slowMachine) throws IOException {
        this.sellers = new Semaphore(sellers, true);
        server = HttpServer.create(new InetSocketAddress(InetAddress.getLoopbackAddress(), 0), 0);
        server.setExecutor(counter);
        server.createContext("/order", call -> {
            try (call) {
                this.sellers.acquire();
                try {
                    Thread.sleep(ONE_ORDER);
                } finally {
                    this.sellers.release();
                }
                if (slowMachine && orders.incrementAndGet() % 10 == 0) {
                    Thread.sleep(COFFEE_MACHINE);
                }
                call.sendResponseHeaders(200, -1);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        });
        server.start();
    }

    int port() {
        return server.getAddress().getPort();
    }

    @Override
    public void close() {
        server.stop(0);
        counter.shutdownNow();
    }
}
