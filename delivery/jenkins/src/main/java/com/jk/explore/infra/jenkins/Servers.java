package com.jk.explore.infra.jenkins;

import com.github.dockerjava.api.model.ExposedPort;
import com.github.dockerjava.api.model.PortBinding;
import com.github.dockerjava.api.model.Ports;
import java.time.Duration;
import org.testcontainers.containers.GenericContainer;
import org.testcontainers.containers.wait.strategy.Wait;
import org.testcontainers.images.builder.ImageFromDockerfile;

/** One small Jenkins, without a login, that only this computer can reach. */
final class Servers {

    /** Built once and kept, because the plugins take a while to download. */
    static final String IMAGE = "infra-lab-jenkins:1";

    private Servers() {
    }

    static GenericContainer<?> start() {
        ImageFromDockerfile image = new ImageFromDockerfile(IMAGE, false)
                .withFileFromClasspath("Dockerfile", "jenkins/Dockerfile")
                .withFileFromClasspath("prepare.groovy", "jenkins/prepare.groovy");
        GenericContainer<?> jenkins = new GenericContainer<>(image)
                .withExposedPorts(8080)
                .withEnv("JAVA_OPTS", "-Xmx256m -XX:+UseSerialGC -Djenkins.install.runSetupWizard=false")
                .withCreateContainerCmdModifier(command -> command.getHostConfig()
                        .withMemory(700 * 1024L * 1024L)
                        .withMemorySwap(700 * 1024L * 1024L)
                        .withPortBindings(new PortBinding(Ports.Binding.bindIp("127.0.0.1"), new ExposedPort(8080))))
                .waitingFor(Wait.forHttp("/api/json").forStatusCode(200).withStartupTimeout(Duration.ofMinutes(3)));
        jenkins.start();
        return jenkins;
    }
}
