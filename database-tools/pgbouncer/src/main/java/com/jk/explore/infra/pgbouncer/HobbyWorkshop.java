package com.jk.explore.infra.pgbouncer;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Properties;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.logging.Level;
import java.util.logging.Logger;

/** A public workshop with few benches and many visitors, and a porter who hands out the benches. */
public final class HobbyWorkshop {

    /** The driver would warn that PgBouncer's own console is not a real PostgreSQL. We know. */
    private static final Logger QUIET = Logger.getLogger("org.postgresql");

    private HobbyWorkshop() {
    }

    public static void main(String[] args) throws Exception {
        System.out.print(run());
    }

    public static String run() throws Exception {
        QUIET.setLevel(Level.OFF);
        Story story = new Story();
        try (Servers servers = new Servers()) {
            String direct = servers.straightToPostgres();
            String porter = servers.throughPgBouncer(Servers.USER);

            story.moment("A BENCH FOR EVERY VISITOR");
            List<Connection> visitors = new ArrayList<>();
            int sentAway = 0;
            for (int visitor = 0; visitor < 100; visitor++) {
                try {
                    visitors.add(open(direct));
                } catch (SQLException e) {
                    sentAway++;
                }
            }
            story.say("100 visitors, " + Servers.BENCHES + " benches");
            story.say("got a bench: " + visitors.size() + ", sent away: " + sentAway);
            closeAll(visitors);

            story.moment("A PORTER AT THE DOOR");
            for (int visitor = 0; visitor < 100; visitor++) {
                visitors.add(open(porter));
            }
            Set<String> benches = ConcurrentHashMap.newKeySet();
            try (ExecutorService crowd = Executors.newVirtualThreadPerTaskExecutor()) {
                List<Future<?>> work = new ArrayList<>();
                for (Connection visitor : visitors) {
                    work.add(crowd.submit(() -> {
                        benches.add(ask(visitor, "select pg_backend_pid() from pg_sleep(0.02)"));
                        return null;
                    }));
                }
                for (Future<?> done : work) {
                    done.get();
                }
            }
            story.say("100 visitors came in, sent away: 0");
            story.say("everybody did a small job, benches in use: "
                    + (benches.size() <= Servers.POOL ? "never more than " + Servers.POOL : "" + benches.size()));
            closeAll(visitors);

            story.moment("WHAT YOU LEAVE ON THE BENCH");
            try (Connection ida = open(porter); Connection max = open(porter)) {
                ida.setAutoCommit(false);
                String bench = ask(ida, "select pg_backend_pid()");
                run(ida, "set statement_timeout = '7s'");
                ida.commit();
                max.setAutoCommit(false);
                boolean same = bench.equals(ask(max, "select pg_backend_pid()"));
                story.say("Ida sets her lamp to 7 and leaves, Max gets the same bench: " + same);
                story.say("Max finds the lamp at: " + ask(max, "show statement_timeout") + "  <- NOT HIS SETTING");
                run(max, "reset statement_timeout");
                max.commit();
            }

            story.moment("ONLY FOR THIS JOB");
            try (Connection ida = open(porter); Connection max = open(porter)) {
                ida.setAutoCommit(false);
                run(ida, "set local statement_timeout = '7s'");
                story.say("Ida sets it with \"set local\", during her job: " + ask(ida, "show statement_timeout"));
                ida.commit();
                story.say("Max comes to the same bench: " + ask(max, "show statement_timeout"));
            }

            story.moment("SOMEBODY FALLS ASLEEP");
            for (int sleeper = 0; sleeper < Servers.POOL; sleeper++) {
                Connection visitor = open(porter);
                visitor.setAutoCommit(false);
                ask(visitor, "select 1");
                visitors.add(visitor);
            }
            story.say(Servers.POOL + " visitors start a job, and fall asleep in the middle");
            try (Connection next = open(porter)) {
                ask(next, "select 1");
                story.say("the next visitor got a bench");
            } catch (SQLException e) {
                story.say("the next visitor waits 2 seconds, and is told: "
                        + (e.getMessage().contains("query_wait_timeout") ? "no bench is free" : e.getMessage()));
            }

            story.moment("ASK THE PORTER");
            try (Connection office = open(servers.throughPgBouncer("pgbouncer") + "&preferQueryMode=simple");
                    Statement sql = office.createStatement(); ResultSet pools = sql.executeQuery("show pools")) {
                while (pools.next()) {
                    if (pools.getString("database").equals(Servers.USER)) {
                        story.say("benches busy: " + pools.getInt("sv_active") + ", visitors waiting: " + pools.getInt("cl_waiting"));
                    }
                }
            }
            closeAll(visitors);
        }
        return story.text();
    }

    static Connection open(String url) throws SQLException {
        Properties login = new Properties();
        login.setProperty("user", Servers.USER);
        login.setProperty("password", Servers.PASSWORD);
        login.setProperty("assumeMinServerVersion", "16");
        return DriverManager.getConnection(url, login);
    }

    static String ask(Connection connection, String question) throws SQLException {
        try (Statement sql = connection.createStatement(); ResultSet answer = sql.executeQuery(question)) {
            answer.next();
            return answer.getString(1);
        }
    }

    private static void run(Connection connection, String command) throws SQLException {
        try (Statement sql = connection.createStatement()) {
            sql.execute(command);
        }
    }

    private static void closeAll(List<Connection> connections) throws SQLException {
        for (Connection connection : connections) {
            connection.close();
        }
        connections.clear();
    }
}
