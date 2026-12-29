package com.jk.explore.infra.websocket;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.net.http.HttpClient;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class AuctioneerTest {

    private final Auctioneer auctioneer = new Auctioneer();
    private HttpClient http;
    private Bidder ada;

    @BeforeEach
    void open() throws Exception {
        auctioneer.open();
        http = HttpClient.newHttpClient();
        ada = new Bidder(http, auctioneer.getPort(), "Ada");
        ada.hears();
    }

    @AfterEach
    void close() throws Exception {
        ada.hangUp();
        auctioneer.stop(1000);
        http.close();
    }

    @Test
    void anEqualBidIsTooLow() throws Exception {
        ada.say("bid 10");
        ada.hears();
        ada.say("bid 10");
        assertEquals("too low, we are at 10", ada.hears());
    }

    @Test
    void whoKnowsNothingGetsEverything() throws Exception {
        ada.say("bid 10");
        ada.hears();
        ada.say("since 0");
        assertEquals("bid 1: Ada offers 10", ada.hears());
    }

    @Test
    void nonsenseDoesNotBreakTheLine() throws Exception {
        ada.say("hello");
        assertEquals("I do not understand", ada.hears());
    }
}
