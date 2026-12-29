package com.jk.explore.infra.alertmanager;

import com.github.dockerjava.api.model.ExposedPort;
import com.github.dockerjava.api.model.PortBinding;
import com.github.dockerjava.api.model.Ports;
import java.time.Duration;
import java.util.Arrays;
import org.testcontainers.Testcontainers;
import org.testcontainers.containers.GenericContainer;
import org.testcontainers.containers.wait.strategy.Wait;
import org.testcontainers.images.builder.Transferable;
import org.testcontainers.utility.DockerImageName;

/** Starts Alertmanager with the rules of the swimming pool. */
final class Servers {

    private static final int PORT = 9093;

    private Servers() {
    }

    /** The telephones ring in this program, so the container has to reach a port on this computer. */
    static GenericContainer<?> alertmanager(String rules, int telephonePort) {
        Testcontainers.exposeHostPorts(telephonePort);
        GenericContainer<?> server = local("prom/alertmanager:v0.35.1", 64, PORT)
                .withAccessToHost(true)
                .withCopyToContainer(Transferable.of(rules.replace("${PORT}", String.valueOf(telephonePort))), "/etc/alertmanager/alertmanager.yml")
                .waitingFor(Wait.forHttp("/-/ready").forPort(PORT).withStartupTimeout(Duration.ofMinutes(1)));
        server.start();
        return server;
    }

    static String address(GenericContainer<?> server) {
        return "http://127.0.0.1:" + server.getMappedPort(PORT);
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
