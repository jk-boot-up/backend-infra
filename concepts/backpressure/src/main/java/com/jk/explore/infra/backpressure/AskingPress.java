package com.jk.explore.infra.backpressure;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Flow;
import java.util.concurrent.TimeUnit;

/** A press that says how many baskets it wants. It gets that many, and never one more. */
final class AskingPress implements Flow.Subscriber<Integer> {

    private final int atOnce;
    private final int enough;
    private final CountDownLatch finished = new CountDownLatch(1);
    private final List<Integer> received = new ArrayList<>();
    private Flow.Subscription pickers;
    private int asked;

    AskingPress(int atOnce, int enough) {
        this.atOnce = atOnce;
        this.enough = enough;
    }

    @Override
    public void onSubscribe(Flow.Subscription subscription) {
        pickers = subscription;
        ask();
    }

    @Override
    public void onNext(Integer basket) {
        received.add(basket);
        if (received.size() == enough) {
            pickers.cancel();
            finished.countDown();
        } else if (received.size() == asked) {
            ask();
        }
    }

    private void ask() {
        asked += atOnce;
        pickers.request(atOnce);
    }

    @Override
    public void onError(Throwable problem) {
        finished.countDown();
    }

    @Override
    public void onComplete() {
        finished.countDown();
    }

    List<Integer> received() throws InterruptedException {
        if (!finished.await(10, TimeUnit.SECONDS)) {
            throw new IllegalStateException("the press is still waiting");
        }
        return received;
    }

    int asked() {
        return asked;
    }
}
