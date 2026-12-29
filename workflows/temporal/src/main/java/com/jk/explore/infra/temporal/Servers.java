package com.jk.explore.infra.temporal;

import com.github.dockerjava.api.model.ExposedPort;
import com.github.dockerjava.api.model.PortBinding;
import com.github.dockerjava.api.model.Ports;
import java.time.Duration;
import java.util.Arrays;
import org.testcontainers.containers.GenericContainer;
import org.testcontainers.containers.wait.strategy.Wait;
import org.testcontainers.utility.DockerImageName;

/** Temporal's own small server for developers, in Docker. It keeps its history in a file inside the container. */
final class Servers {

    static final String IMAGE = "temporalio/temporal:1.11.0";
    private static final int PORT = 7233;

    private Servers() {
    }

    static GenericContainer<?> start() {
        GenericContainer<?> server = local(IMAGE, 256, PORT)
                .withCommand("server", "start-dev", "--ip", "0.0.0.0", "--headless", "--log-level", "error")
                .waitingFor(Wait.forListeningPort().withStartupTimeout(Duration.ofMinutes(2)));
        server.start();
        return server;
    }

    static String address(GenericContainer<?> server) {
        return server.getHost() + ":" + server.getMappedPort(PORT);
    }

    /** A container whose ports are published on 127.0.0.1 only, on free port numbers, with a memory limit. */
    static GenericContainer<?> local(String image, int megabytes, Integer... ports) {
        return new GenericContainer<>(DockerImageName.parse(image))
                .withExposedPorts(ports)
                .withCreateContainerCmdModifier(command -> command.getHostConfig()
                        .withMemory(megabytes * 1024L * 1024L)
                        .withMemorySwap(megabytes * 1024L * 1024L)
                        .withPortBindings(Arrays.stream(ports)
                                .map(p -> new PortBinding(Ports.Binding.bindIp("127.0.0.1"), new ExposedPort(p)))
                                .toList()));
    }
}
