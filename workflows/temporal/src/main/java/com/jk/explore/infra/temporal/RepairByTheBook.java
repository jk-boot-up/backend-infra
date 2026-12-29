package com.jk.explore.infra.temporal;

import io.temporal.activity.ActivityOptions;
import io.temporal.common.RetryOptions;
import io.temporal.workflow.Workflow;
import java.time.Duration;

/** Ordinary Java, read from top to bottom. Temporal writes every finished step in its history. */
public final class RepairByTheBook implements Repair {

    private final Bench bench = Workflow.newActivityStub(Bench.class, ActivityOptions.newBuilder()
            .setStartToCloseTimeout(Duration.ofMinutes(10))
            .setRetryOptions(RetryOptions.newBuilder().setInitialInterval(Duration.ofHours(1)).setBackoffCoefficient(2).build())
            .build());

    private String step = "waiting on the shelf";
    private boolean agreed;

    @Override
    public String restore(String violin) {
        bench.takeApart(violin);
        bench.orderStrings(violin);

        step = "waiting for the customer to agree";
        if (!Workflow.await(Duration.ofDays(14), () -> agreed)) {
            bench.cancelStrings(violin);
            step = "sent back";
            return "sent back, nobody answered for two weeks";
        }

        bench.glue(violin);
        step = "the glue is drying";
        Workflow.sleep(Duration.ofDays(30));
        step = "finished";
        return "sings again";
    }

    @Override
    public void customerAgrees() {
        agreed = true;
    }

    @Override
    public String howFar() {
        return step;
    }
}
