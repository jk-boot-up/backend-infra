package com.jk.explore.infra.transactions;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import java.util.concurrent.CyclicBarrier;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

/** Two sellers who each need the honey and the candles, at the very same moment. */
final class TwoSellers {

    /** What the database says when two wait for each other: somebody has to begin again. */
    private static final String BEGIN_AGAIN = "40001";

    private final String shop;
    private final AtomicInteger sentAway = new AtomicInteger();

    TwoSellers(String shop) {
        this.shop = shop;
    }

    /** Each seller takes one piece of both things, in the given order. Returns how often somebody had to begin again. */
    int sell(List<String> rosa, List<String> tom) throws Exception {
        boolean opposite = !rosa.equals(tom);
        CyclicBarrier bothHoldOne = new CyclicBarrier(2);
        try (ExecutorService sellers = Executors.newFixedThreadPool(2)) {
            Future<?> one = sellers.submit(() -> sellUntilItWorks(rosa, opposite ? bothHoldOne : null));
            Future<?> two = sellers.submit(() -> sellUntilItWorks(tom, opposite ? bothHoldOne : null));
            one.get(30, TimeUnit.SECONDS);
            two.get(30, TimeUnit.SECONDS);
        }
        return sentAway.get();
    }

    private Void sellUntilItWorks(List<String> order, CyclicBarrier bothHoldOne) throws Exception {
        CyclicBarrier meeting = bothHoldOne;
        while (true) {
            try (Till till = new Till(shop, Connection.TRANSACTION_READ_COMMITTED)) {
                takeOne(till, order.get(0));
                if (meeting != null) {
                    meeting.await(10, TimeUnit.SECONDS);
                    meeting = null;
                }
                takeOne(till, order.get(1));
                till.commit();
                return null;
            } catch (SQLException problem) {
                if (!BEGIN_AGAIN.equals(problem.getSQLState())) {
                    throw problem;
                }
                sentAway.incrementAndGet();
            }
        }
    }

    private static void takeOne(Till till, String thing) throws SQLException {
        till.change("update shelf set pieces = pieces - 1 where thing = ?", thing);
    }
}
