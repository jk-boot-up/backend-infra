package com.jk.explore.infra.temporal;

import io.temporal.workflow.QueryMethod;
import io.temporal.workflow.SignalMethod;
import io.temporal.workflow.WorkflowInterface;
import io.temporal.workflow.WorkflowMethod;

/** One repair from the first look to the collection. It may take weeks. */
@WorkflowInterface
public interface Repair {

    @WorkflowMethod
    String restore(String violin);

    /** The customer says yes. This can arrive at any time while the repair is running. */
    @SignalMethod
    void customerAgrees();

    /** A question that changes nothing. */
    @QueryMethod
    String howFar();
}
