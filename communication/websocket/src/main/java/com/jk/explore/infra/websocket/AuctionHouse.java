package com.jk.explore.infra.websocket;

import java.net.http.HttpClient;

/** An old clock is for sale, and people at home want to hear every bid in the moment it is made. */
public final class AuctionHouse {

    private AuctionHouse() {
    }

    public static void main(String[] args) throws Exception {
        System.out.print(run());
    }

    public static String run() throws Exception {
        Story story = new Story();

        story.moment("ANYTHING NEW");
        int questions = 0;
        int news = 0;
        for (int second = 1; second <= 60; second++) {
            questions++;
            news += second % 20 == 0 ? 1 : 0;
        }
        story.say("asking every second for a minute: " + questions + " questions, " + news + " with something new");

        Auctioneer auctioneer = new Auctioneer();
        auctioneer.open();
        try (HttpClient http = HttpClient.newHttpClient()) {
            int port = auctioneer.getPort();

            story.moment("THE LINE STAYS OPEN");
            Bidder ada = new Bidder(http, port, "Ada");
            story.say("Ada calls once and hears: " + ada.hears());
            Bidder ben = new Bidder(http, port, "Ben");
            Bidder cleo = new Bidder(http, port, "Cleo");
            ben.hears();
            cleo.hears();

            story.moment("EVERYBODY HEARS IT");
            ada.say("bid 100");
            story.say("Ada says: bid 100");
            story.say("Ada hears:  " + ada.hears());
            story.say("Ben hears:  " + ben.hears());
            story.say("Cleo hears: " + cleo.hears());

            story.moment("ONLY FOR ONE");
            ben.say("bid 90");
            story.say("Ben says: bid 90, and only he hears: " + ben.hears());
            ben.say("bid 120");
            story.say("Ben says: bid 120, and all hear: " + ben.hears());
            ada.hears();
            cleo.hears();

            story.moment("ARE YOU STILL THERE");
            cleo.ping();
            story.say("a tiny knock on a quiet line, the answer: " + cleo.hears());

            story.moment("THE LINE BREAKS");
            cleo.hangUp();
            story.say("the others hear: " + ada.hears());
            ben.hears();
            ada.say("bid 150");
            ada.hears();
            ben.hears();
            ben.say("bid 180");
            ada.hears();
            ben.hears();
            story.say("while Cleo is away, 2 more bids are made");

            story.moment("WHAT DID I MISS");
            Bidder back = new Bidder(http, port, "Cleo");
            back.hears();
            back.say("since 2");
            story.say("Cleo calls again: I know everything up to bid 2");
            story.say("Cleo hears: " + back.hears());
            story.say("Cleo hears: " + back.hears());
            ada.hangUp();
            ben.hangUp();
            back.hangUp();
        } finally {
            auctioneer.stop(1000);
        }
        return story.text();
    }
}
