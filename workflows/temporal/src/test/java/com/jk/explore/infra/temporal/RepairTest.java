package com.jk.explore.infra.temporal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.temporal.client.WorkflowClient;
import io.temporal.client.WorkflowStub;
import io.temporal.testing.TestWorkflowEnvironment;
import io.temporal.worker.WorkerFactory;
import java.util.List;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class RepairTest {

    private final OldBench bench = new OldBench();
    private TestWorkflowEnvironment temporal;
    private WorkerFactory worker;
    private Repair violin;

    @BeforeEach
    void open() {
        temporal = TestWorkflowEnvironment.newInstance();
        worker = ViolinWorkshop.comesToWork(temporal.getWorkflowClient(), bench);
        violin = ViolinWorkshop.newRepair(temporal.getWorkflowClient(), "test");
        WorkflowClient.start(violin::restore, "test");
    }

    @AfterEach
    void close() {
        worker.shutdownNow();
        temporal.close();
    }

    @Test
    void withAYesTheViolinSings() {
        violin.customerAgrees();
        assertEquals("sings again", WorkflowStub.fromTyped(violin).getResult(String.class));
        assertEquals(List.of("take apart", "order strings", "glue"), bench.done());
    }

    @Test
    void withoutAYesTheStringsAreCancelled() {
        assertTrue(WorkflowStub.fromTyped(violin).getResult(String.class).startsWith("sent back"));
        assertEquals("cancel strings", bench.done().getLast());
    }
}
