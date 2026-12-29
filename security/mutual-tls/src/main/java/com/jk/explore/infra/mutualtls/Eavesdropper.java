package com.jk.explore.infra.mutualtls;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.InetAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.charset.StandardCharsets;

/** Sits between the two, passes everything on, and writes down every byte. */
final class Eavesdropper implements AutoCloseable {

    private final ServerSocket door = new ServerSocket(0, 50, InetAddress.getLoopbackAddress());
    private final ByteArrayOutputStream notes = new ByteArrayOutputStream();

    Eavesdropper(int realPort) throws IOException {
        Thread.ofVirtual().start(() -> {
            while (!door.isClosed()) {
                try {
                    Socket here = door.accept();
                    Socket there = new Socket(InetAddress.getLoopbackAddress(), realPort);
                    Thread.ofVirtual().start(() -> passOn(here, there));
                    Thread.ofVirtual().start(() -> passOn(there, here));
                } catch (IOException closed) {
                    return;
                }
            }
        });
    }

    private void passOn(Socket from, Socket to) {
        byte[] piece = new byte[4096];
        try (from; to) {
            InputStream in = from.getInputStream();
            OutputStream out = to.getOutputStream();
            for (int length = in.read(piece); length >= 0; length = in.read(piece)) {
                synchronized (notes) {
                    notes.write(piece, 0, length);
                }
                out.write(piece, 0, length);
                out.flush();
            }
        } catch (IOException over) {
            // One side has hung up. That is how every conversation ends.
        }
    }

    boolean hasRead(String text) {
        synchronized (notes) {
            return notes.size() > 0 && notes.toString(StandardCharsets.ISO_8859_1).contains(text);
        }
    }

    int port() {
        return door.getLocalPort();
    }

    @Override
    public void close() throws IOException {
        door.close();
    }
}
