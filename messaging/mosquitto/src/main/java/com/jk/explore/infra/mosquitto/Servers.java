package com.jk.explore.infra.mosquitto;

import com.github.dockerjava.api.model.ExposedPort;
import com.github.dockerjava.api.model.PortBinding;
import com.github.dockerjava.api.model.Ports;
import java.time.Duration;
import java.util.Arrays;
import org.testcontainers.containers.GenericContainer;
import org.testcontainers.containers.wait.strategy.Wait;
import org.testcontainers.utility.DockerImageName;
import org.testcontainers.utility.MountableFile;

/** Starts Mosquitto, a very small MQTT broker. */
final class Servers {

    private static final int PORT = 1883;

    private Servers() {
    }

    static GenericContainer<?> mosquitto() {
        GenericContainer<?> broker = local("eclipse-mosquitto:2.1.4-alpine", 32, PORT)
                .withCopyFileToContainer(MountableFile.forClasspathResource("mosquitto/mosquitto.conf"), "/mosquitto/config/mosquitto.conf")
                .waitingFor(Wait.forListeningPort().withStartupTimeout(Duration.ofMinutes(1)));
        broker.start();
        return broker;
    }

    static int port(GenericContainer<?> broker) {
        return broker.getMappedPort(PORT);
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
