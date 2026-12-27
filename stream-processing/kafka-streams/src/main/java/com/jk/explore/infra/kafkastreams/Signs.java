package com.jk.explore.infra.kafkastreams;

import java.time.Duration;
import org.apache.kafka.common.serialization.Serdes;
import org.apache.kafka.streams.StreamsBuilder;
import org.apache.kafka.streams.Topology;
import org.apache.kafka.streams.kstream.Consumed;
import org.apache.kafka.streams.kstream.Grouped;
import org.apache.kafka.streams.kstream.Joined;
import org.apache.kafka.streams.kstream.KStream;
import org.apache.kafka.streams.kstream.KTable;
import org.apache.kafka.streams.kstream.Materialized;
import org.apache.kafka.streams.kstream.Produced;
import org.apache.kafka.streams.kstream.TimeWindows;

/** What happens to every event from a barrier. */
final class Signs {

    static final String BARRIERS = "barriers";
    static final String TICKETS = "season-tickets";
    static final String GREETINGS = "greetings";
    static final String FREE = "free-spaces";
    static final String BUSY = "busy-times";
    static final int SPACES = 10;

    private Signs() {
    }

    static Topology topology() {
        var text = Serdes.String();
        StreamsBuilder builder = new StreamsBuilder();
        KStream<String, String> barriers = builder.stream(BARRIERS, Consumed.with(text, text));

        barriers.groupByKey().aggregate(() -> SPACES,
                (park, event, free) -> event.startsWith("in") ? free - 1 : free + 1,
                Materialized.<String, Integer, org.apache.kafka.streams.state.KeyValueStore<org.apache.kafka.common.utils.Bytes, byte[]>>as(FREE)
                        .withKeySerde(text).withValueSerde(Serdes.Integer()));

        KStream<String, String> comingIn = barriers.filter((park, event) -> event.startsWith("in"));
        comingIn.groupByKey().windowedBy(TimeWindows.ofSizeWithNoGrace(Duration.ofMinutes(20)))
                .count(Materialized.as(BUSY));

        KTable<String, String> tickets = builder.table(TICKETS, Consumed.with(text, text));
        comingIn.selectKey((park, event) -> event.substring(3))
                .join(tickets, (event, owner) -> "Welcome back, " + owner, Joined.with(text, text, text))
                .to(GREETINGS, Produced.with(text, text));
        return builder.build();
    }
}
