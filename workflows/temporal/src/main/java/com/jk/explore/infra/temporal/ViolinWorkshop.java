package com.jk.explore.infra.temporal;

import io.temporal.api.history.v1.HistoryEvent;
import io.temporal.client.WorkflowClient;
import io.temporal.client.WorkflowOptions;
import io.temporal.client.WorkflowStub;
import io.temporal.serviceclient.WorkflowServiceStubs;
import io.temporal.serviceclient.WorkflowServiceStubsOptions;
import io.temporal.testing.TestWorkflowEnvironment;
import io.temporal.worker.Worker;
import io.temporal.worker.WorkerFactory;
import java.time.Duration;
import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.logging.Level;
import java.util.logging.Logger;
import org.testcontainers.containers.GenericContainer;

/** A violin repair takes weeks. The person at the bench goes home, falls ill or changes, and the repair goes on. */
public final class ViolinWorkshop {

    private static final String SHELF = "violins";
    private static final Logger QUIET = Logger.getLogger("io.grpc");

    private ViolinWorkshop() {
    }

    public static void main(String[] args) throws Exception {
        System.out.print(run());
        // The test server sometimes leaves an idle thread behind, which would keep the program open for a minute.
        System.exit(0);
    }

    public static String run() throws Exception {
        QUIET.setLevel(Level.OFF);
        Story story = new Story();
        try (GenericContainer<?> server = Servers.start()) {
            WorkflowServiceStubs line = WorkflowServiceStubs.newServiceStubs(
                    WorkflowServiceStubsOptions.newBuilder().setTarget(Servers.address(server)).build());
            try {
                peopleComeAndGo(story, WorkflowClient.newInstance(line));
            } finally {
                line.shutdownNow();
                line.awaitTermination(5, TimeUnit.SECONDS);
            }
        }
        timePasses(story);
        return story.text();
    }

    /** With a real server: the repair lives there, and not in the program that does the work. */
    private static void peopleComeAndGo(Story story, WorkflowClient client) throws InterruptedException {
        OldBench bench = new OldBench();
        WorkerFactory anna = comesToWork(client, bench);

        story.moment("A JOB THAT TAKES WEEKS");
        Repair violin = newRepair(client, "violin-of-1890");
        WorkflowClient.start(violin::restore, "violin-of-1890");
        waitFor(bench, "order strings");
        story.say("Anna is at the bench, done so far: " + bench.done());

        story.moment("HOW FAR IS IT");
        story.say("the customer asks, the answer: " + violin.howFar());

        story.moment("THE WORKSHOP CLOSES");
        goesHome(anna);
        story.say("Anna goes home, nobody is at the bench");
        violin.customerAgrees();
        story.say("the customer says yes in the meantime, done so far: " + bench.done());

        story.moment("SOMEBODY ELSE CARRIES ON");
        WorkerFactory ben = comesToWork(client, bench);
        waitFor(bench, "glue");
        story.say("Ben comes to work, done now: " + bench.done());
        story.say("the answer to \"how far\": " + violin.howFar());
        goesHome(ben);
    }

    /** With a small server inside this program. It can jump over waiting time, so 30 days take a moment. */
    private static void timePasses(Story story) {
        story.moment("THIRTY DAYS OF PATIENCE");
        OldBench bench = new OldBench();
        tellOne(story, bench, "violin", true);

        story.moment("THE GLUE SHOP IS CLOSED");
        OldBench withoutGlue = new OldBench();
        withoutGlue.noGlueFor(3);
        tellOne(story, withoutGlue, "cello", true);

        story.moment("NOBODY ANSWERS");
        tellOne(story, new OldBench(), "viola", false);
    }

    private static void tellOne(Story story, OldBench bench, String instrument, boolean customerAgrees) {
        try (TestWorkflowEnvironment temporal = TestWorkflowEnvironment.newInstance()) {
            WorkflowClient client = temporal.getWorkflowClient();
            WorkerFactory dan = comesToWork(client, bench);
            Repair repair = newRepair(client, instrument);
            WorkflowClient.start(repair::restore, instrument);
            if (customerAgrees) {
                repair.customerAgrees();
            }
            String result = WorkflowStub.fromTyped(repair).getResult(String.class);
            story.say("the " + instrument + ": " + result);
            story.say("done: " + bench.done());
            story.say("days that passed: " + days(client, instrument));
            dan.shutdownNow();
        }
    }

    /** From the first to the last line in the history that Temporal keeps for this repair. */
    private static long days(WorkflowClient client, String instrument) {
        List<HistoryEvent> history = client.fetchHistory(instrument).getEvents();
        long seconds = history.getLast().getEventTime().getSeconds() - history.getFirst().getEventTime().getSeconds();
        return Duration.ofSeconds(seconds).toDays();
    }

    /** A worker: the program that has the code, and does the steps. There can be many, on many computers. */
    static WorkerFactory comesToWork(WorkflowClient client, Bench bench) {
        WorkerFactory factory = WorkerFactory.newInstance(client);
        Worker worker = factory.newWorker(SHELF);
        worker.registerWorkflowImplementationTypes(RepairByTheBook.class);
        worker.registerActivitiesImplementations(bench);
        factory.start();
        return factory;
    }

    private static void goesHome(WorkerFactory factory) {
        factory.shutdown();
        factory.awaitTermination(10, TimeUnit.SECONDS);
    }

    static Repair newRepair(WorkflowClient client, String name) {
        return client.newWorkflowStub(Repair.class,
                WorkflowOptions.newBuilder().setTaskQueue(SHELF).setWorkflowId(name).build());
    }

    private static void waitFor(OldBench bench, String step) throws InterruptedException {
        for (int i = 0; i < 400 && !bench.done().contains(step); i++) {
            Thread.sleep(50);
        }
        if (!bench.done().contains(step)) {
            throw new IllegalStateException("still only " + bench.done());
        }
        Thread.sleep(500); // The step is done at the bench. Give Temporal a moment to write it down as well.
    }
}
