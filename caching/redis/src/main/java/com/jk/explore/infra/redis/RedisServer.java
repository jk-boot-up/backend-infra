package com.jk.explore.infra.redis;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;
import redis.clients.jedis.RedisClient;

/** A real Redis in a throwaway Docker container, on a free local port, removed on close. */
public final class RedisServer implements AutoCloseable {

    static final String IMAGE = "redis:8.12.2-alpine";

    private final String container;
    private RedisClient client;

    private RedisServer(String container) {
        this.container = container;
    }

    /** Starts Redis with extra settings, for example {@code "--appendonly", "yes"}. */
    public static RedisServer start(String... settings) {
        return startOn("bridge", settings);
    }

    static RedisServer startOn(String network, String... settings) {
        String name = "shop-redis-" + ProcessHandle.current().pid() + "-" + System.nanoTime();
        List<String> command = new ArrayList<>(List.of("docker", "run", "-d", "--name", name, "--network", network,
                "--memory", "96m", "--memory-swap", "96m", "-p", "127.0.0.1::6379", IMAGE, "redis-server"));
        command.addAll(List.of(settings));
        RedisServer server = new RedisServer(name);
        try {
            run(command.toArray(String[]::new));
            server.waitUntilReady();
            return server;
        } catch (RuntimeException e) {
            server.close();
            throw e;
        }
    }

    /** One connection pool to this server, made on first use. */
    public RedisClient client() {
        if (client == null) {
            String line = run("docker", "port", container, "6379/tcp").lines()
                    .filter(l -> l.startsWith("127.0.0.1:")).findFirst().orElseThrow();
            client = RedisClient.create("127.0.0.1", Integer.parseInt(line.substring(line.lastIndexOf(':') + 1)));
        }
        return client;
    }

    String name() {
        return container;
    }

    /** Pulls the plug: the process dies at once, with no time to tidy up. */
    public void crash() {
        disconnect();
        run("docker", "kill", container);
    }

    public void startAgain() {
        run("docker", "start", container);
        waitUntilReady();
    }

    /** Runs a command inside the container. */
    String exec(String... command) {
        List<String> all = new ArrayList<>(List.of("docker", "exec", container));
        all.addAll(List.of(command));
        return run(all.toArray(String[]::new)).strip();
    }

    @Override
    public void close() {
        disconnect();
        run("docker", "rm", "-f", "-v", container);
    }

    private void disconnect() {
        if (client != null) {
            client.close();
            client = null;
        }
    }

    private void waitUntilReady() {
        waitFor(() -> exec("redis-cli", "ping").equals("PONG"));
    }

    static void waitFor(java.util.function.BooleanSupplier ready) {
        long end = System.nanoTime() + TimeUnit.SECONDS.toNanos(30);
        while (System.nanoTime() < end) {
            try {
                if (ready.getAsBoolean()) {
                    return;
                }
            } catch (IllegalStateException e) {
                // not up yet
            }
            pause(100);
        }
        throw new IllegalStateException("Redis did not become ready in 30 seconds");
    }

    static void pause(long millis) {
        try {
            Thread.sleep(millis);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException(e);
        }
    }

    static String run(String... command) {
        try {
            Process process = new ProcessBuilder(command).redirectErrorStream(true).start();
            String output = new String(process.getInputStream().readAllBytes());
            if (process.waitFor() != 0) {
                throw new IllegalStateException(String.join(" ", command) + "\n" + output);
            }
            return output;
        } catch (IOException e) {
            throw new IllegalStateException("Is Docker installed and running?", e);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException(e);
        }
    }
}
