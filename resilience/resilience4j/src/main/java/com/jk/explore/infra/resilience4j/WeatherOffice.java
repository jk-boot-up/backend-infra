package com.jk.explore.infra.resilience4j;

import java.util.concurrent.atomic.AtomicInteger;

/** The other service. The story decides how well it feels. */
final class WeatherOffice {

    static final class NoAnswer extends RuntimeException {
        private static final long serialVersionUID = 1L;

        NoAnswer() {
            super("nobody answers");
        }
    }

    private final AtomicInteger calls = new AtomicInteger();
    private volatile int failuresLeft;
    private volatile long answerTakes;

    String forecast() {
        calls.incrementAndGet();
        if (failuresLeft > 0) {
            failuresLeft--;
            throw new NoAnswer();
        }
        if (answerTakes > 0) {
            try {
                Thread.sleep(answerTakes);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                throw new NoAnswer();
            }
        }
        return "sunny";
    }

    void failsNext(int times) {
        failuresLeft = times;
    }

    void answersAfter(long millis) {
        answerTakes = millis;
    }

    /** How often the phone rang since the last time somebody asked. */
    int calls() {
        return calls.getAndSet(0);
    }
}
