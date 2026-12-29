package com.jk.explore.infra.backpressure;

import java.util.concurrent.Flow;

/** Pickers who only pick what somebody has asked for. */
final class AskedPickers implements Flow.Publisher<Integer> {

    private int picked;

    @Override
    public void subscribe(Flow.Subscriber<? super Integer> press) {
        press.onSubscribe(new Flow.Subscription() {

            private long wanted;
            private boolean busy;
            private boolean cancelled;

            @Override
            public void request(long baskets) {
                wanted += baskets;
                if (busy) {
                    return;               // asked while a basket is being handed over: the loop below goes on
                }
                busy = true;
                while (wanted > 0 && !cancelled) {
                    wanted--;
                    press.onNext(++picked);
                }
                busy = false;
            }

            @Override
            public void cancel() {
                cancelled = true;
            }
        });
    }

    int picked() {
        return picked;
    }
}
