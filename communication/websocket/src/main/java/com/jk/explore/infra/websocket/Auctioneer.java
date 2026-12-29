package com.jk.explore.infra.websocket;

import java.net.InetSocketAddress;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import org.java_websocket.WebSocket;
import org.java_websocket.handshake.ClientHandshake;
import org.java_websocket.server.WebSocketServer;

/** The server side. Every line stays open, so the auctioneer can speak to everybody at any moment. */
final class Auctioneer extends WebSocketServer {

    private final CountDownLatch ready = new CountDownLatch(1);
    /** Every accepted bid, so that somebody who was away can catch up. */
    private final List<String> bids = new ArrayList<>();
    private int highest;

    Auctioneer() {
        super(new InetSocketAddress("127.0.0.1", 0), 1);
        setReuseAddr(true);
    }

    void open() throws InterruptedException {
        setDaemon(true);
        start();
        if (!ready.await(10, TimeUnit.SECONDS)) {
            throw new IllegalStateException("the auction house did not open");
        }
    }

    @Override
    public void onStart() {
        ready.countDown();
    }

    @Override
    public void onOpen(WebSocket line, ClientHandshake hello) {
        String path = hello.getResourceDescriptor();
        line.setAttachment(path.substring(path.lastIndexOf('=') + 1));
        line.send("welcome " + line.<String>getAttachment());
    }

    @Override
    public synchronized void onMessage(WebSocket line, String text) {
        String[] words = text.split(" ");
        String name = line.getAttachment();
        switch (words[0]) {
            case "bid" -> {
                int amount = Integer.parseInt(words[1]);
                if (amount <= highest) {
                    line.send("too low, we are at " + highest);
                    return;
                }
                highest = amount;
                bids.add("bid " + (bids.size() + 1) + ": " + name + " offers " + amount);
                broadcast(bids.getLast());
            }
            case "since" -> bids.stream().skip(Integer.parseInt(words[1])).forEach(line::send);
            default -> line.send("I do not understand");
        }
    }

    @Override
    public void onClose(WebSocket line, int code, String reason, boolean remote) {
        String name = line.getAttachment();
        if (name != null) {
            broadcast(name + " has left");
        }
    }

    @Override
    public void onError(WebSocket line, Exception problem) {
        if (line != null) {
            line.close();
        }
    }
}
