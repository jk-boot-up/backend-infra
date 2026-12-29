package com.jk.explore.infra.k6;

import java.io.IOException;
import org.testcontainers.Testcontainers;
import org.testcontainers.containers.GenericContainer;
import org.testcontainers.images.builder.Transferable;
import org.testcontainers.utility.MountableFile;

/** Starts k6 in a container and lets its visitors loose on a kiosk that runs on this computer. */
final class Visitors implements AutoCloseable {

    static final String IMAGE = "grafana/k6:2.4.0";

    /** What k6 measured. All times are in milliseconds. */
    record Result(int promiseKept, double perSecond, double average, double median, double slowest5Percent, double failed) {
    }

    private final GenericContainer<?> k6;

    Visitors() {
        k6 = Servers.local(IMAGE, 160)
                .withAccessToHost(true)
                .withCopyFileToContainer(MountableFile.forClasspathResource("visitors.js"), "/visitors.js")
                .withCreateContainerCmdModifier(command -> command.withEntrypoint("sleep", "3600"));
        k6.start();
    }

    /** Sends this many customers every second, no matter how fast the kiosk is. */
    Result everySecond(int customers, int seconds, Kiosk kiosk) throws IOException, InterruptedException {
        Testcontainers.exposeHostPorts(kiosk.port());
        var run = k6.execInContainer("k6", "run", "--quiet", "--no-color",
                "-e", "PORT=" + kiosk.port(), "-e", "RATE=" + customers, "-e", "SECONDS=" + seconds, "/visitors.js");
        String[] numbers = run.getStdout().strip().split(" ");
        if (numbers.length != 5) {
            throw new IllegalStateException(run.getStdout() + run.getStderr());
        }
        return new Result(run.getExitCode(), Double.parseDouble(numbers[0]), Double.parseDouble(numbers[1]), Double.parseDouble(numbers[2]), Double.parseDouble(numbers[3]),
                Double.parseDouble(numbers[4]));
    }

    @Override
    public void close() {
        k6.stop();
    }
}
