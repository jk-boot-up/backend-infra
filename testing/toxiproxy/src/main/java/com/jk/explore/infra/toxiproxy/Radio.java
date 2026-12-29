package com.jk.explore.infra.toxiproxy;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpRequest.BodyPublishers;
import java.net.http.HttpResponse.BodyHandlers;
import java.time.Duration;
import java.util.ArrayDeque;
import java.util.Deque;

/** The radio of the polar station. Reports that do not get through stay in a notebook. */
final class Radio {

    private final URI home;
    private final Duration patience;
    private final Deque<String> notebook = new ArrayDeque<>();

    Radio(String address, Duration patience) {
        this.home = URI.create(address + "/report");
        this.patience = patience;
    }

    /** Tries once. A new line for every report, so that no old one helps by accident. */
    boolean send(String report) throws InterruptedException {
        HttpRequest call = HttpRequest.newBuilder(home).timeout(patience).POST(BodyPublishers.ofString(report)).build();
        HttpClient http = HttpClient.newBuilder().version(HttpClient.Version.HTTP_1_1).build();
        try {
            return http.send(call, BodyHandlers.ofString()).body().equals("thank you");
        } catch (IOException nothingHeard) {
            return false;
        } finally {
            http.shutdownNow();
        }
    }

    void sendOrKeep(String report) throws InterruptedException {
        notebook.add(report);
        sendNotebook();
    }

    /** Sends the oldest report first, and stops as soon as one does not get through. */
    void sendNotebook() throws InterruptedException {
        while (!notebook.isEmpty() && send(notebook.peek())) {
            notebook.poll();
        }
    }

    int waiting() {
        return notebook.size();
    }
}
