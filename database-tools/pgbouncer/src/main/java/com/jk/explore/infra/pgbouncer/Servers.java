package com.jk.explore.infra.pgbouncer;

import com.github.dockerjava.api.model.ExposedPort;
import com.github.dockerjava.api.model.PortBinding;
import com.github.dockerjava.api.model.Ports;
import java.time.Duration;
import java.util.Arrays;
import org.testcontainers.containers.GenericContainer;
import org.testcontainers.containers.Network;
import org.testcontainers.containers.wait.strategy.Wait;
import org.testcontainers.utility.DockerImageName;

/** One small PostgreSQL, and PgBouncer in front of it. The password is for this local lab only. */
final class Servers implements AutoCloseable {

    static final String POSTGRES = "postgres:19.0-alpine";
    static final String PGBOUNCER = "edoburu/pgbouncer:v1.26.2-p0";
    static final String USER = "workshop";
    static final String PASSWORD = "only-for-this-lab";
    /** PostgreSQL has this many workbenches, and PgBouncer uses only a few of them. */
    static final int BENCHES = 20;
    static final int POOL = 5;

    private final Network network = Network.newNetwork();
    private final GenericContainer<?> postgres;
    private final GenericContainer<?> bouncer;

    Servers() {
        postgres = local(POSTGRES, 160, 5432)
                .withNetwork(network).withNetworkAliases("postgres")
                .withEnv("POSTGRES_USER", USER).withEnv("POSTGRES_PASSWORD", PASSWORD)
                .withCommand("postgres", "-c", "max_connections=" + BENCHES, "-c", "superuser_reserved_connections=1",
                        "-c", "reserved_connections=0", "-c", "shared_buffers=32MB")
                .waitingFor(Wait.forLogMessage(".*database system is ready to accept connections.*", 2)
                        .withStartupTimeout(Duration.ofMinutes(2)));
        bouncer = local(PGBOUNCER, 32, 5432)
                .withNetwork(network)
                .withEnv("DB_HOST", "postgres").withEnv("DB_USER", USER).withEnv("DB_PASSWORD", PASSWORD)
                .withEnv("AUTH_TYPE", "scram-sha-256").withEnv("POOL_MODE", "transaction")
                .withEnv("DEFAULT_POOL_SIZE", String.valueOf(POOL)).withEnv("MAX_CLIENT_CONN", "300")
                .withEnv("QUERY_WAIT_TIMEOUT", "2").withEnv("ADMIN_USERS", USER)
                .waitingFor(Wait.forListeningPort().withStartupTimeout(Duration.ofMinutes(1)));
        postgres.start();
        bouncer.start();
    }

    String straightToPostgres() {
        return "jdbc:postgresql://127.0.0.1:" + postgres.getMappedPort(5432) + "/" + USER;
    }

    /** In transaction mode, statements that the server remembers by name need care, so the driver does not use them. */
    String throughPgBouncer(String database) {
        return "jdbc:postgresql://127.0.0.1:" + bouncer.getMappedPort(5432) + "/" + database + "?prepareThreshold=0";
    }

    @Override
    public void close() {
        bouncer.stop();
        postgres.stop();
        network.close();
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
