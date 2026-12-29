package com.jk.explore.infra.resilience4j;

import io.github.resilience4j.bulkhead.Bulkhead;
import io.github.resilience4j.bulkhead.BulkheadConfig;
import io.github.resilience4j.bulkhead.BulkheadFullException;
import io.github.resilience4j.circuitbreaker.CallNotPermittedException;
import io.github.resilience4j.circuitbreaker.CircuitBreaker;
import io.github.resilience4j.circuitbreaker.CircuitBreakerConfig;
import io.github.resilience4j.core.IntervalFunction;
import io.github.resilience4j.retry.Retry;
import io.github.resilience4j.retry.RetryConfig;
import io.github.resilience4j.timelimiter.TimeLimiter;
import io.github.resilience4j.timelimiter.TimeLimiterConfig;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeoutException;
import java.util.function.Supplier;
import java.util.stream.IntStream;

/** A radio station phones the weather office before every bulletin, and must never go silent. */
public final class RadioStation {

    private static final Duration PAUSE = Duration.ofMillis(300);

    private RadioStation() {
    }

    public static void main(String[] args) throws Exception {
        System.out.print(run());
    }

    public static String run() throws Exception {
        Story story = new Story();
        WeatherOffice office = new WeatherOffice();

        story.moment("NOBODY ANSWERS");
        office.failsNext(1);
        story.say("one short hiccup at the weather office, and the bulletin says: " + onAir(office::forecast));

        story.moment("CALL AGAIN");
        office.failsNext(2);
        office.calls();
        Retry retry = Retry.of("weather", RetryConfig.custom().maxAttempts(3).waitDuration(Duration.ofMillis(10)).build());
        story.say("up to 3 calls, the bulletin says: " + onAir(Retry.decorateSupplier(retry, office::forecast)));
        story.say("calls made: " + office.calls());

        story.moment("WAIT LONGER EACH TIME");
        IntervalFunction doubling = IntervalFunction.ofExponentialBackoff(Duration.ofSeconds(1), 2);
        story.say("pauses between the calls: "
                + String.join(", ", IntStream.rangeClosed(1, 5).mapToObj(i -> doubling.apply(i) / 1000 + "s").toList()));
        IntervalFunction mixed = IntervalFunction.ofExponentialRandomBackoff(Duration.ofSeconds(1), 2, 0.5);
        long different = IntStream.range(0, 50).mapToLong(station -> mixed.apply(3)).distinct().count();
        story.say("50 stations with a little chance in it, all calling at the same moment: " + (different == 1));

        try (ExecutorService phones = Executors.newVirtualThreadPerTaskExecutor()) {
            story.moment("HANG UP IN TIME");
            office.answersAfter(60_000);
            TimeLimiter patience = TimeLimiter.of(TimeLimiterConfig.custom().timeoutDuration(Duration.ofMillis(100)).build());
            long start = System.nanoTime();
            String heard;
            try {
                heard = patience.executeFutureSupplier(() -> phones.submit(office::forecast));
            } catch (TimeoutException e) {
                heard = "we hang up";
            }
            story.say("the office takes a minute to answer: " + heard);
            story.say("the show had to wait less than two seconds: " + (System.nanoTime() - start < 2_000_000_000L));
            office.answersAfter(0);

            story.moment("STOP CALLING");
            CircuitBreaker switchboard = CircuitBreaker.of("weather", CircuitBreakerConfig.custom()
                    .slidingWindowSize(4).minimumNumberOfCalls(4).failureRateThreshold(50)
                    .waitDurationInOpenState(PAUSE).permittedNumberOfCallsInHalfOpenState(2).build());
            Supplier<String> guarded = CircuitBreaker.decorateSupplier(switchboard, office::forecast);
            office.failsNext(1000);
            office.calls();
            int refused = 0;
            for (int bulletin = 0; bulletin < 20; bulletin++) {
                try {
                    guarded.get();
                } catch (CallNotPermittedException e) {
                    refused++;
                } catch (WeatherOffice.NoAnswer e) {
                    // A real call that failed. The switchboard has counted it.
                }
            }
            story.say("20 bulletins, calls that really went out: " + office.calls());
            story.say("refused at once by the switchboard: " + refused + ", it is " + switchboard.getState());

            story.moment("ONE CAREFUL CALL");
            office.failsNext(0);
            Thread.sleep(PAUSE.toMillis() + 100);
            story.say("after a pause, one call may pass: " + guarded.get() + ", the switchboard is " + switchboard.getState());
            story.say("the second one works too: " + guarded.get() + ", the switchboard is " + switchboard.getState());

            story.moment("NOT ALL LINES AT ONCE");
            Bulkhead twoLines = Bulkhead.of("weather", BulkheadConfig.custom().maxConcurrentCalls(2)
                    .maxWaitDuration(Duration.ZERO).build());
            CountDownLatch busy = new CountDownLatch(2);
            CountDownLatch hangUp = new CountDownLatch(1);
            List<Future<String>> calls = new ArrayList<>();
            for (int line = 0; line < 2; line++) {
                calls.add(phones.submit(() -> twoLines.executeCallable(() -> {
                    busy.countDown();
                    hangUp.await();
                    return "sunny";
                })));
            }
            busy.await();
            String third;
            try {
                third = twoLines.executeSupplier(office::forecast);
            } catch (BulkheadFullException e) {
                third = "no, both weather lines are busy";
            }
            story.say("5 lines in the house, 2 for the weather, a third weather call: " + third);
            story.say("lines still free for the news: " + (5 - 2));
            hangUp.countDown();
            for (Future<String> call : calls) {
                call.get();
            }
        }

        story.moment("SAY SOMETHING USEFUL");
        office.failsNext(1000);
        String lastKnown = "sunny, as we heard an hour ago";
        Supplier<String> everything = Retry.decorateSupplier(retry, office::forecast);
        String bulletin;
        try {
            bulletin = everything.get();
        } catch (WeatherOffice.NoAnswer e) {
            bulletin = lastKnown;
        }
        story.say("the office is closed, the bulletin says: " + bulletin);
        return story.text();
    }

    private static String onAir(Supplier<String> call) {
        try {
            return call.get();
        } catch (WeatherOffice.NoAnswer e) {
            return "... silence  <- DEAD AIR";
        }
    }
}
