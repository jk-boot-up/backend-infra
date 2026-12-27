package com.jk.explore.infra.kafkastreams;

import com.github.dockerjava.api.model.ExposedPort;
import com.github.dockerjava.api.model.PortBinding;
import com.github.dockerjava.api.model.Ports;
import java.io.IOException;
import java.net.ServerSocket;
import java.util.Arrays;
import org.testcontainers.containers.GenericContainer;
import org.testcontainers.utility.DockerImageName;

/** Throwaway servers in Docker. Only this computer can reach them, and they are removed after the run. */
final class Servers {

    private Servers() {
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

    /** For servers that must know their own address before they start: the port on this computer is chosen first. */
    static GenericContainer<?> localOn(int portHere, String image, int megabytes, int port) {
        return new GenericContainer<>(DockerImageName.parse(image))
                .withExposedPorts(port)
                .withCreateContainerCmdModifier(command -> command.getHostConfig()
                        .withMemory(megabytes * 1024L * 1024L)
                        .withMemorySwap(megabytes * 1024L * 1024L)
                        .withPortBindings(new PortBinding(Ports.Binding.bindIpAndPort("127.0.0.1", portHere), new ExposedPort(port))));
    }

    static int freePort() throws IOException {
        try (ServerSocket socket = new ServerSocket(0)) {
            return socket.getLocalPort();
        }
    }
}
