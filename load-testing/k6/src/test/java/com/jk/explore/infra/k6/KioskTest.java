package com.jk.explore.infra.k6;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse.BodyHandlers;
import org.junit.jupiter.api.Test;

class KioskTest {

    @Test
    void oneOrderKeepsASellerBusyForAMoment() throws Exception {
        try (Kiosk kiosk = new Kiosk(1, false); HttpClient customer = HttpClient.newHttpClient()) {
            HttpRequest order = HttpRequest.newBuilder(URI.create("http://127.0.0.1:" + kiosk.port() + "/order")).build();
            long start = System.nanoTime();
            assertEquals(200, customer.send(order, BodyHandlers.discarding()).statusCode());
            assertTrue(System.nanoTime() - start >= 50_000_000);
        }
    }
}
