package com.jk.explore.infra.flink;

import java.time.Duration;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.stream.Stream;
import org.apache.flink.api.common.eventtime.WatermarkGenerator;
import org.apache.flink.api.common.eventtime.WatermarkOutput;
import org.apache.flink.api.common.eventtime.Watermark;
import org.apache.flink.api.common.eventtime.WatermarkStrategy;
import org.apache.flink.api.common.typeinfo.Types;
import org.apache.flink.api.connector.source.util.ratelimit.RateLimiterStrategy;
import org.apache.flink.configuration.Configuration;
import org.apache.flink.configuration.RestartStrategyOptions;
import org.apache.flink.connector.datagen.source.DataGeneratorSource;
import org.apache.flink.connector.datagen.source.GeneratorFunction;
import org.apache.flink.streaming.api.datastream.DataStream;
import org.apache.flink.streaming.api.datastream.SingleOutputStreamOperator;
import org.apache.flink.streaming.api.environment.StreamExecutionEnvironment;
import org.apache.flink.streaming.api.functions.windowing.ProcessWindowFunction;
import org.apache.flink.streaming.api.windowing.assigners.TumblingEventTimeWindows;
import org.apache.flink.streaming.api.windowing.windows.TimeWindow;
import org.apache.flink.util.CloseableIterator;
import org.apache.flink.util.Collector;
import org.apache.flink.util.OutputTag;

/** A bank that watches card payments while they happen. */
public final class CardGuard {

    private static final AtomicBoolean BROKEN_ONCE = new AtomicBoolean();

    private CardGuard() {
    }

    public static void main(String[] args) throws Exception {
        System.out.print(run());
    }

    public static String run() throws Exception {
        Story story = new Story();
        thieves(story);
        hours(story);
        breaks(story);
        return story.text();
    }

    private static void thieves(Story story) throws Exception {
        story.moment("A TINY PAYMENT, THEN A BIG ONE");
        story.say("card A pays 1 and, 20 seconds later, 900");
        story.say("card B pays 40, then 900");
        warnings(new Payment("A", 1, 10), new Payment("B", 40, 12), new Payment("A", 900, 30), new Payment("B", 900, 35))
                .forEach(story::say);

        story.moment("FORGETTING AFTER A MINUTE");
        story.say("card C pays 1 and, 5 minutes later, 900");
        story.say("warnings: " + warnings(new Payment("C", 1, 10), new Payment("D", 20, 200), new Payment("C", 900, 310)).size());
    }

    private static List<String> warnings(Payment... payments) throws Exception {
        return collect(payments(local(), payments).keyBy(Payment::card).process(new TinyThenBig()));
    }

    private static void hours(Story story) throws Exception {
        story.moment("PAYMENTS FOR EACH HOUR");
        OutputTag<Payment> tooLate = new OutputTag<>("too late", Types.GENERIC(Payment.class));
        SingleOutputStreamOperator<String> hourly = payments(local(),
                new Payment("A", 10, 8 * 3600 + 100), new Payment("B", 20, 8 * 3600 + 3590), new Payment("C", 5, 9 * 3600 + 5),
                new Payment("D", 30, 8 * 3600 + 3595), new Payment("E", 7, 9 * 3600 + 1800), new Payment("F", 99, 8 * 3600 + 50))
                .windowAll(TumblingEventTimeWindows.of(Duration.ofHours(1)))
                .sideOutputLateData(tooLate)
                .process(new org.apache.flink.streaming.api.functions.windowing.ProcessAllWindowFunction<Payment, String, TimeWindow>() {
                    private static final long serialVersionUID = 1L;

                    @Override
                    public void process(Context context, Iterable<Payment> payments, Collector<String> out) {
                        int sum = 0;
                        for (Payment payment : payments) {
                            sum += payment.amount();
                        }
                        out.collect(context.window().getStart() / 3_600_000 + " o'clock: " + sum);
                    }
                });
        DataStream<String> late = hourly.getSideOutput(tooLate).map(p -> "put aside: card " + p.card() + ", " + p.amount()).returns(Types.STRING);
        List<String> all = collect(hourly.union(late)).stream().sorted().toList();
        story.say("one payment from just before 9 arrives a little after 9, and still counts for 8 o'clock");
        all.stream().filter(line -> line.contains("clock")).forEach(story::say);

        story.moment("A PAYMENT THAT COMES FAR TOO LATE");
        story.say("one from 8:00 arrives after half past 9, when 8 o'clock is long finished");
        all.stream().filter(line -> line.startsWith("put")).forEach(story::say);
    }

    private static void breaks(Story story) throws Exception {
        story.moment("THE COMPUTER BREAKS");
        BROKEN_ONCE.set(false);
        Configuration settings = new Configuration();
        settings.set(RestartStrategyOptions.RESTART_STRATEGY, "fixed-delay");
        settings.set(RestartStrategyOptions.RESTART_STRATEGY_FIXED_DELAY_ATTEMPTS, 3);
        settings.set(RestartStrategyOptions.RESTART_STRATEGY_FIXED_DELAY_DELAY, Duration.ofMillis(100));
        StreamExecutionEnvironment cluster = StreamExecutionEnvironment.createLocalEnvironment(1, settings);
        cluster.enableCheckpointing(100);
        GeneratorFunction<Long, Long> one = number -> 1L;
        DataGeneratorSource<Long> source = new DataGeneratorSource<>(one, 2000, RateLimiterStrategy.perSecond(1000), Types.LONG);
        DataStream<Long> total = cluster.fromSource(source, WatermarkStrategy.noWatermarks(), "payments of 1")
                .keyBy(amount -> "bank").reduce(Long::sum);
        DataStream<Long> watched = total.map(sum -> {
            if (sum == 1200 && BROKEN_ONCE.compareAndSet(false, true)) {
                throw new IllegalStateException("the computer breaks");
            }
            return sum;
        }).returns(Types.LONG);
        long last = 0;
        try (CloseableIterator<Long> sums = watched.executeAndCollect("total")) {
            while (sums.hasNext()) {
                last = Math.max(last, sums.next());
            }
        }
        story.say("2000 payments of 1 arrive, and after 1200 the computer breaks: " + BROKEN_ONCE.get());
        story.say("Flink goes back to its last checkpoint and carries on, the total: " + last);
    }

    private static StreamExecutionEnvironment local() {
        return StreamExecutionEnvironment.createLocalEnvironment(1);
    }

    /** Payments with their own time; stragglers of up to ten seconds are waited for. */
    private static DataStream<Payment> payments(StreamExecutionEnvironment cluster, Payment... payments) {
        return cluster.fromData(Types.GENERIC(Payment.class), payments)
                .assignTimestampsAndWatermarks(WatermarkStrategy.<Payment>forGenerator(c -> new TenSeconds())
                        .withTimestampAssigner((payment, before) -> payment.second() * 1000));
    }

    /** Moves the clock after every payment, so the story does not depend on real time. */
    private static final class TenSeconds implements WatermarkGenerator<Payment> {
        private long latest = Long.MIN_VALUE + 10_001;

        @Override
        public void onEvent(Payment payment, long time, WatermarkOutput output) {
            latest = Math.max(latest, time);
            output.emitWatermark(new Watermark(latest - 10_001));
        }

        @Override
        public void onPeriodicEmit(WatermarkOutput output) {
            // the clock moves with the payments only
        }
    }

    private static List<String> collect(DataStream<String> stream) throws Exception {
        try (CloseableIterator<String> results = stream.executeAndCollect()) {
            return Stream.generate(() -> results.hasNext() ? results.next() : null).takeWhile(java.util.Objects::nonNull).toList();
        }
    }
}
