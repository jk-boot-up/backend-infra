package com.jk.explore.infra.websocket;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.WebSocket;
import java.nio.ByteBuffer;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.CompletionStage;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;

/** The client side: any browser or program that can keep a line open. Here it is the client that comes with Java. */
final class Bidder implements WebSocket.Listener {

    private final BlockingQueue<String> heard = new LinkedBlockingQueue<>();
    private final StringBuilder unfinished = new StringBuilder();
    private final WebSocket line;

    Bidder(HttpClient http, int port, String name) {
        line = http.newWebSocketBuilder().buildAsync(URI.create("ws://127.0.0.1:" + port + "/?name=" + name), this).join();
    }

    void say(String text) {
        line.sendText(text, true).join();
    }

    void ping() {
        line.sendPing(ByteBuffer.allocate(0)).join();
    }

    /** The next thing that was said, or an error after ten seconds of silence. */
    String hears() throws InterruptedException {
        String text = heard.poll(10, TimeUnit.SECONDS);
        if (text == null) {
            throw new IllegalStateException("nothing was said");
        }
        return text;
    }

    void hangUp() {
        line.sendClose(WebSocket.NORMAL_CLOSURE, "bye").join();
    }

    @Override
    public CompletionStage<?> onText(WebSocket socket, CharSequence data, boolean last) {
        unfinished.append(data);
        if (last) {
            heard.add(unfinished.toString());
            unfinished.setLength(0);
        }
        socket.request(1);
        return null;
    }

    @Override
    public CompletionStage<?> onPong(WebSocket socket, ByteBuffer message) {
        heard.add("(still there)");
        socket.request(1);
        return null;
    }
}
