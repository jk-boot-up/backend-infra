package com.jk.explore.infra.timescaledb;

import java.sql.Connection;
import java.sql.SQLException;

/** A greenhouse that measures its temperature every minute. */
public final class Greenhouse {

    static final String IMAGE = "timescale/timescaledb:2.32.3-pg18";

    private Greenhouse() {
    }

    public static void main(String[] args) throws Exception {
        System.out.print(run());
    }

    public static String run() throws Exception {
        Story story = new Story();
        try (var server = Servers.local(IMAGE, 320, 5432)
                .withEnv("POSTGRES_PASSWORD", "story-only").withEnv("TIMESCALEDB_TELEMETRY", "off").withEnv("TZ", "UTC")
                .waitingFor(org.testcontainers.containers.wait.strategy.Wait.forLogMessage(".*database system is ready to accept connections.*", 2))) {
            server.start();
            String url = "jdbc:postgresql://127.0.0.1:" + server.getMappedPort(5432) + "/postgres";
            try (Connection db = Sql.connect(url, "postgres", "story-only")) {
                Sql.run(db, "SET timezone = 'UTC'");
                measure(story, db);
            }
        }
        return story.text();
    }

    private static void measure(Story story, Connection db) throws SQLException {
        story.moment("A MONTH OF MEASUREMENTS");
        Sql.run(db, "CREATE TABLE temperature (at timestamptz NOT NULL, room int NOT NULL, degrees numeric NOT NULL)");
        Sql.rows(db, "SELECT create_hypertable('temperature', by_range('at', INTERVAL '1 day'))");
        Sql.run(db, """
                INSERT INTO temperature
                SELECT t, room, 20 + room + (extract(hour FROM t)::int % 12) / 2.0
                FROM generate_series('2030-06-01'::timestamptz, '2030-06-30 23:59'::timestamptz, INTERVAL '1 minute') AS t,
                     generate_series(1, 4) AS room
                """);
        Sql.run(db, "ANALYZE temperature");
        story.say("measurements: " + Sql.one(db, "SELECT count(*) FROM temperature"));
        story.say("pieces inside the table, one for each day: " + chunks(db));

        story.moment("AN AVERAGE FOR EACH DAY");
        Sql.rows(db, """
                SELECT to_char(time_bucket('1 day', at), 'YYYY-MM-DD'), round(avg(degrees), 2), max(degrees)::numeric(4,1)
                FROM temperature WHERE at < '2030-06-04' GROUP BY 1 ORDER BY 1
                """).forEach(row -> story.say("day, average, hottest:  " + row));

        story.moment("ONE DAY ONLY");
        String plan = String.join("\n", Sql.rows(db, "EXPLAIN SELECT max(degrees) FROM temperature WHERE at >= '2030-06-15' AND at < '2030-06-16'"));
        long opened = java.util.regex.Pattern.compile("_hyper_\\d+_\\d+_chunk").matcher(plan).results().map(r -> r.group()).distinct().count();
        story.say("looking at June 15, pieces opened: " + opened);

        story.moment("AVERAGES THAT ARE ALWAYS READY");
        Sql.run(db, """
                CREATE MATERIALIZED VIEW hourly WITH (timescaledb.continuous) AS
                SELECT time_bucket('1 hour', at) AS hour, room, avg(degrees) AS average FROM temperature GROUP BY 1, 2 WITH NO DATA
                """);
        Sql.run(db, "CALL refresh_continuous_aggregate('hourly', '2030-06-01', '2030-07-01')");
        story.say("172800 measurements became " + Sql.one(db, "SELECT count(*) FROM hourly") + " hourly averages");
        Sql.run(db, "INSERT INTO temperature VALUES ('2030-06-10 12:30', 1, 81)");
        Sql.run(db, "CALL refresh_continuous_aggregate('hourly', '2030-06-10', '2030-06-11')");
        story.say("a heater fails on June 10, only that day is worked out again, average at noon: "
                + Sql.one(db, "SELECT round(average, 2) FROM hourly WHERE hour = '2030-06-10 12:00' AND room = 1"));

        story.moment("PACKING OLD DAYS AWAY");
        Sql.run(db, "ALTER TABLE temperature SET (timescaledb.enable_columnstore, timescaledb.segmentby = 'room', timescaledb.orderby = 'at')");
        for (String chunk : Sql.rows(db, "SELECT show_chunks('temperature', older_than => '2030-06-15'::timestamptz)::text")) {
            Sql.run(db, "CALL convert_to_columnstore('" + chunk + "'::regclass)");
        }
        story.say("the packed days need less than half of the space: " + Sql.one(db, """
                SELECT sum(after_compression_total_bytes) * 2 < sum(before_compression_total_bytes)
                FROM chunk_columnstore_stats('temperature')
                """).equals("t"));
        story.say("and can still be asked, hottest on June 2: "
                + Sql.one(db, "SELECT max(degrees)::numeric(4,1) FROM temperature WHERE at >= '2030-06-02' AND at < '2030-06-03'"));

        story.moment("FORGETTING ON PURPOSE");
        Sql.rows(db, "SELECT drop_chunks('temperature', older_than => '2030-06-22'::timestamptz)");
        story.say("three weeks are dropped in one step, pieces left: " + chunks(db));
        story.say("the hourly averages of the dropped weeks are still there: "
                + Sql.one(db, "SELECT count(*) > 0 FROM hourly WHERE hour < '2030-06-08'").equals("t"));
    }

    private static String chunks(Connection db) throws SQLException {
        return Sql.one(db, "SELECT count(*) FROM show_chunks('temperature')");
    }
}
