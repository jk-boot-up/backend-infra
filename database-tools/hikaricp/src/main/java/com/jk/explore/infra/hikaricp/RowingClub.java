package com.jk.explore.infra.hikaricp;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.Optional;

/** A rowing club on a lake. Building a new boat for every guest takes far longer than the trip itself. */
public final class RowingClub {

    private RowingClub() {
    }

    public static void main(String[] args) throws Exception {
        System.out.print(run());
    }

    public static String run() throws Exception {
        Story story = new Story();

        story.moment("A NEW BOAT FOR EVERY GUEST");
        Lake lake = new Lake("one");
        for (int i = 0; i < 100; i++) {
            lake.getConnection().close();
        }
        story.say("100 trips, boats built: " + lake.built());

        story.moment("A BOATHOUSE");
        Lake second = new Lake("two");
        try (Boathouse house = new Boathouse(second, 3, 1000)) {
            for (int i = 0; i < 100; i++) {
                house.trip();
            }
            waitForBoats(house, 3);
            story.say("100 trips, boats built: " + second.built());
        }

        story.moment("ALL BOATS ARE OUT");
        try (Boathouse house = new Boathouse(new Lake("three"), 2, 300)) {
            Connection one = house.take().orElseThrow();
            Connection two = house.take().orElseThrow();
            story.say("2 boats, 2 are out, a third guest waits a moment and gets one: " + house.take().isPresent());
            one.close();
            Optional<Connection> third = house.take();
            story.say("one comes back, he gets one: " + third.isPresent());
            third.orElseThrow().close();
            two.close();
        }

        story.moment("SOMEBODY FORGETS TO COME BACK");
        try (Boathouse house = new Boathouse(new Lake("four"), 2, 300)) {
            for (int i = 0; i < 2; i++) {
                forgetful(house);
            }
            story.say("two guests leave their boats on the other side, out: " + house.board().getActiveConnections()
                    + ", in the house: " + house.board().getIdleConnections());
            story.say("from now on, nobody gets a boat: " + house.take().isPresent() + "  <- WRONG");
        }
        try (Boathouse house = new Boathouse(new Lake("five"), 2, 300)) {
            for (int i = 0; i < 50; i++) {
                house.trip();
            }
            story.say("with 'try', every boat comes back, out after 50 trips: " + house.board().getActiveConnections());
        }

        story.moment("CLEAN IT BEFORE THE NEXT GUEST");
        try (Boathouse house = new Boathouse(new Lake("six"), 1, 300)) {
            Connection messy = house.take().orElseThrow();
            messy.setAutoCommit(false);
            messy.close();
            Connection next = house.take().orElseThrow();
            story.say("a guest changes a setting and leaves, the next one finds it as usual: " + next.getAutoCommit());
            next.close();
        }

        story.moment("MORE BOATS ARE NOT FASTER");
        for (int boats : new int[] {2, 4, 50}) {
            story.say("60 guests, " + boats + " boats, 4 landing places: " + SaturdayRush.minutes(60, boats) + " minutes");
        }
        return story.text();
    }

    /** The mistake this story warns about: a connection that is taken and never closed. */
    private static void forgetful(Boathouse house) throws SQLException {
        house.take().orElseThrow();
    }

    private static void waitForBoats(Boathouse house, int boats) throws InterruptedException {
        for (int i = 0; i < 100 && house.board().getTotalConnections() < boats; i++) {
            Thread.sleep(50);
        }
    }
}
