package com.jk.explore.infra.toxiproxy;

import com.github.dockerjava.api.model.ExposedPort;
import com.github.dockerjava.api.model.PortBinding;
import com.github.dockerjava.api.model.Ports;
import java.time.Duration;
import java.util.Arrays;
import org.testcontainers.Testcontainers;
import org.testcontainers.containers.GenericContainer;
import org.testcontainers.containers.wait.strategy.Wait;
import org.testcontainers.utility.DockerImageName;

/** Starts Toxiproxy: a line between two programs that can be made bad on purpose. */
final class Servers {

    static final int CONTROL = 8474;
    static final int LINE = 8666;

    private Servers() {
    }

    /** The proxy runs in a container, and has to reach a program on this computer. */
    static GenericContainer<?> toxiproxy(int homePort) {
        Testcontainers.exposeHostPorts(homePort);
        GenericContainer<?> proxy = local("ghcr.io/shopify/toxiproxy:2.13.0", 48, CONTROL, LINE)
                .withAccessToHost(true)
                .waitingFor(Wait.forHttp("/version").forPort(CONTROL).withStartupTimeout(Duration.ofMinutes(1)));
        proxy.start();
        return proxy;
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
