package com.jk.explore.infra.flink;

import org.apache.flink.api.common.functions.OpenContext;
import org.apache.flink.api.common.state.ValueState;
import org.apache.flink.api.common.state.ValueStateDescriptor;
import org.apache.flink.streaming.api.functions.KeyedProcessFunction;
import org.apache.flink.util.Collector;

/** Warns when a tiny payment is followed by a big one on the same card within a minute. */
public class TinyThenBig extends KeyedProcessFunction<String, Payment, String> {

    private static final long serialVersionUID = 1L;

    private transient ValueState<Long> tinyPaymentAt;

    @Override
    public void open(OpenContext context) {
        tinyPaymentAt = getRuntimeContext().getState(new ValueStateDescriptor<>("tiny payment at", Long.class));
    }

    @Override
    public void processElement(Payment payment, Context context, Collector<String> warnings) throws Exception {
        if (payment.amount() >= 500 && tinyPaymentAt.value() != null) {
            warnings.collect("STOP card " + payment.card() + ": " + payment.amount() + " right after a tiny payment");
        }
        tinyPaymentAt.clear();
        if (payment.amount() <= 1) {
            tinyPaymentAt.update(context.timestamp());
            context.timerService().registerEventTimeTimer(context.timestamp() + 60_000);
        }
    }

    /** A minute has passed: forget the tiny payment, unless there was a newer one. */
    @Override
    public void onTimer(long time, OnTimerContext context, Collector<String> warnings) throws Exception {
        if (tinyPaymentAt.value() != null && tinyPaymentAt.value() + 60_000 == time) {
            tinyPaymentAt.clear();
        }
    }
}
