package com.jk.explore.infra.opentofu;

import java.io.IOException;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;
import org.testcontainers.containers.Container.ExecResult;
import org.testcontainers.containers.GenericContainer;
import org.testcontainers.utility.MountableFile;

/** The tofu command in a container, with the plan of the camp next to it. */
final class Tofu implements AutoCloseable {

    static final String IMAGE = "ghcr.io/opentofu/opentofu:1.13.14";
    private static final Pattern PLAN = Pattern.compile("Plan: (\\d+) to add, (\\d+) to change, (\\d+) to destroy");

    private final GenericContainer<?> computer;

    Tofu() throws IOException, InterruptedException {
        computer = Servers.local(IMAGE, 256)
                .withCopyFileToContainer(MountableFile.forClasspathResource("camp"), "/camp")
                .withWorkingDirectory("/camp")
                .withCreateContainerCmdModifier(command -> command.withEntrypoint("sleep", "3600"));
        computer.start();
        must("tofu", "init", "-no-color", "-input=false");
    }

    /** What would happen, in one short line. */
    String plan(String... options) throws IOException, InterruptedException {
        return read(must(with(options, "tofu", "plan", "-no-color", "-input=false")));
    }

    static String read(String plan) {
        Matcher numbers = PLAN.matcher(plan);
        return numbers.find()
                ? "add " + numbers.group(1) + ", change " + numbers.group(2) + ", take away " + numbers.group(3)
                : "nothing to do";
    }

    void apply(String... options) throws IOException, InterruptedException {
        must(with(options, "tofu", "apply", "-no-color", "-input=false", "-auto-approve"));
    }

    void destroy() throws IOException, InterruptedException {
        must("tofu", "destroy", "-no-color", "-input=false", "-auto-approve");
    }

    /** Runs a tofu command that is allowed to say no. */
    boolean accepts(String... command) throws IOException, InterruptedException {
        return computer.execInContainer(command).getExitCode() == 0;
    }

    /** What really stands on the field. */
    List<String> field(String camp) throws IOException, InterruptedException {
        ExecResult found = computer.execInContainer("ls", "field/" + camp);
        return found.getStdout().lines().map(file -> file.replace(".txt", "")).toList();
    }

    String must(String... command) throws IOException, InterruptedException {
        ExecResult result = computer.execInContainer(command);
        if (result.getExitCode() != 0) {
            throw new IllegalStateException(String.join(" ", command) + "\n" + result.getStdout() + result.getStderr());
        }
        return result.getStdout();
    }

    private static String[] with(String[] options, String... command) {
        return Stream.concat(Stream.of(command), Stream.of(options)).toArray(String[]::new);
    }

    @Override
    public void close() {
        computer.stop();
    }
}
