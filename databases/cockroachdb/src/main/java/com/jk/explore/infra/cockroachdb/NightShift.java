package com.jk.explore.infra.cockroachdb;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import org.testcontainers.containers.GenericContainer;
import org.testcontainers.containers.Network;

/** A night at a hospital whose duty list lives on three servers. */
public final class NightShift {

    static final String IMAGE = "cockroachdb/cockroach:v26.4.3";
    private static final String TRY_AGAIN = "40001";

    private NightShift() {
    }

    public static void main(String[] args) throws Exception {
        System.out.print(run());
    }

    public static String run() throws Exception {
        Story story = new Story();
        List<GenericContainer<?>> servers = new ArrayList<>();
        try (Network network = Network.newNetwork()) {
            try {
                for (int i = 1; i <= 3; i++) {
                    GenericContainer<?> server = Servers.local(IMAGE, 560, 26257).withNetwork(network).withNetworkAliases("db" + i)
                            .withCommand("start", "--insecure", "--join=db1,db2,db3", "--advertise-addr=db" + i,
                                    "--listen-addr=0.0.0.0:26257", "--store=path=cockroach-data,ballast-size=0", "--cache=32MiB", "--max-sql-memory=48MiB", "--max-go-memory=200MiB")
                            .waitingFor(new org.testcontainers.containers.wait.strategy.LogMessageWaitStrategy()
                                    .withRegEx("(?s).*(initialize the cluster|cockroach init|node starting).*"));
                    servers.add(server);
                    server.start();
                }
                formCluster(servers.getFirst());
                night(story, servers);
            } finally {
                servers.forEach(GenericContainer::stop);
            }
        }
        return story.text();
    }

    private static void night(Story story, List<GenericContainer<?>> servers) throws Exception {
        try (Connection first = connect(servers.get(0)); Connection second = connect(servers.get(1))) {
            story.moment("THREE SERVERS, ONE LIST");
            Sql.run(first, "CREATE TABLE duty (doctor STRING PRIMARY KEY, on_duty BOOL NOT NULL)");
            Sql.run(first, "INSERT INTO duty VALUES ('Dr. Amin', true), ('Dr. Berg', true)");
            story.say("written through server 1, read through server 2: " + Sql.rows(second, "SELECT doctor FROM duty WHERE on_duty ORDER BY doctor"));

            story.moment("TWO DOCTORS GO HOME");
            first.setAutoCommit(false);
            second.setAutoCommit(false);
            story.say("Dr. Amin looks: " + onDuty(first) + " on duty, so I can go");
            story.say("Dr. Berg looks: " + onDuty(second) + " on duty, so I can go");
            int refused = 0;
            Sql.run(first, "UPDATE duty SET on_duty = false WHERE doctor = 'Dr. Amin'");
            refused += finish(first) ? 0 : 1;
            boolean bergRefused = false;
            try {
                Sql.run(second, "UPDATE duty SET on_duty = false WHERE doctor = 'Dr. Berg'");
                bergRefused = !finish(second);
            } catch (SQLException e) {
                requireTryAgain(e);
                second.rollback();
                bergRefused = true;
            }
            refused += bergRefused ? 1 : 0;
            story.say("changes refused by the database: " + refused);
            first.setAutoCommit(true);
            second.setAutoCommit(true);

            story.moment("TRYING AGAIN");
            String left = bergRefused ? "Dr. Berg" : "Dr. Amin";
            int now = onDuty(second);
            story.say("the refused doctor looks again: " + now + " on duty" + (now > 1 ? "" : ", so I must stay"));
            story.say("still on duty tonight: " + Sql.rows(second, "SELECT doctor FROM duty WHERE on_duty").equals(List.of(left)));

            waitForCopies(first);
            story.moment("A SERVER BREAKS");
            servers.get(2).getDockerClient().killContainerCmd(servers.get(2).getContainerId()).exec();
            story.say("server 3 is switched off without warning");
            Sql.run(first, "INSERT INTO duty VALUES ('Dr. Cruz', true)");
            story.say("Dr. Cruz signs in through server 1");
            story.say("doctors on the list, read through server 2: " + Sql.one(second, "SELECT count(*) FROM duty"));
        }
    }

    private static int onDuty(Connection db) throws SQLException {
        return Integer.parseInt(Sql.one(db, "SELECT count(*) FROM duty WHERE on_duty"));
    }

    private static boolean finish(Connection db) throws SQLException {
        try {
            db.commit();
            return true;
        } catch (SQLException e) {
            requireTryAgain(e);
            db.rollback();
            return false;
        }
    }

    private static void requireTryAgain(SQLException e) throws SQLException {
        if (!TRY_AGAIN.equals(e.getSQLState())) {
            throw e;
        }
    }

    /** Every piece of data must have its three copies before a server may fail safely. */
    private static void waitForCopies(Connection db) throws SQLException, InterruptedException {
        for (int attempt = 0; attempt < 120; attempt++) {
            if (Sql.one(db, "SELECT count(*) FROM [SHOW CLUSTER RANGES] WHERE array_length(replicas, 1) < 3").equals("0")) {
                return;
            }
            Thread.sleep(500);
        }
        throw new IllegalStateException("The copies were not made in a minute");
    }

    private static void formCluster(GenericContainer<?> server) throws Exception {
        for (int attempt = 0; attempt < 60; attempt++) {
            if (server.execInContainer("./cockroach", "init", "--insecure", "--host=db1").getExitCode() == 0) {
                return;
            }
            Thread.sleep(500);
        }
        throw new IllegalStateException("The cluster was not formed");
    }

    private static Connection connect(GenericContainer<?> server) throws InterruptedException {
        return Sql.connect("jdbc:postgresql://127.0.0.1:" + server.getMappedPort(26257) + "/defaultdb?sslmode=disable", "root", "");
    }
}
