package com.jk.explore.infra.clickhouse;

import java.sql.Connection;
import java.sql.SQLException;

/** A city that lends out bicycles, and two million rides to ask about. */
public final class BikeRides {

    static final String IMAGE = "clickhouse/clickhouse-server:26.12.9-alpine";

    private BikeRides() {
    }

    public static void main(String[] args) throws Exception {
        System.out.print(run());
    }

    public static String run() throws Exception {
        Story story = new Story();
        try (var server = Servers.local(IMAGE, 800, 8123)
                .withEnv("CLICKHOUSE_USER", "story").withEnv("CLICKHOUSE_PASSWORD", "story-only")) {
            server.start();
            String url = "jdbc:clickhouse://127.0.0.1:" + server.getMappedPort(8123) + "/default";
            try (Connection db = Sql.connect(url, "story", "story-only")) {
                rides(story, db);
            }
        }
        return story.text();
    }

    private static void rides(Story story, Connection db) throws SQLException {
        story.moment("TWO MILLION RIDES");
        Sql.run(db, """
                CREATE TABLE rides (day Date, station LowCardinality(String), bike UInt32, minutes UInt16, comment String)
                ENGINE = MergeTree PARTITION BY toYYYYMM(day) ORDER BY (station, day)
                SETTINGS min_bytes_for_wide_part = 0 -- one file for each column, also in small tables
                """);
        Sql.run(db, """
                INSERT INTO rides SELECT toDate('2030-01-01') + number % 180,
                    ['harbour', 'park', 'station', 'museum'][1 + intDiv(number % 10, 3)],
                    number % 5000, 5 + number % 40, concat('ride number ', toString(cityHash64(number)))
                FROM numbers(2000000)
                """);
        story.say("rides stored: " + Sql.one(db, "SELECT count() FROM rides"));

        story.moment("THE BUSIEST STATIONS");
        Sql.rows(db, """
                SELECT rpad(station, 8), count(), concat('average ', toString(round(avg(minutes), 1)), ' minutes')
                FROM rides GROUP BY station ORDER BY count() DESC, station
                """).forEach(story::say);

        story.moment("READING ONLY WHAT IS NEEDED");
        String share = """
                SELECT ceil(100 * sumIf(column_data_compressed_bytes, column = '%s') / sum(column_data_compressed_bytes))::UInt32
                FROM system.parts_columns WHERE table = 'rides' AND database = 'default' AND active
                """;
        story.say("the comments fill " + Sql.one(db, share.formatted("comment")) + " percent of the disk space");
        story.say("the question about stations and minutes never opens them, it reads "
                + Sql.one(db, share.replace("= '%s'", "IN ('station', 'minutes')")) + " percent");

        story.moment("ONE MONTH ONLY");
        story.say("months on disk: " + Sql.one(db, "SELECT uniqExact(partition) FROM system.parts WHERE table = 'rides' AND active"));
        String march = "SELECT count() FROM rides WHERE day >= '2030-03-01' AND day < '2030-04-01'";
        story.say("rides in March: " + Sql.one(db, march));
        story.say("months opened to answer that: " + monthsRead(db, march));

        story.moment("A TOTAL THAT IS ALWAYS READY");
        Sql.run(db, "CREATE TABLE minutes_per_station (station String, minutes UInt64) ENGINE = SummingMergeTree ORDER BY station");
        Sql.run(db, "CREATE MATERIALIZED VIEW add_up TO minutes_per_station AS SELECT station, sum(minutes) AS minutes FROM rides GROUP BY station");
        Sql.run(db, "INSERT INTO rides VALUES ('2030-07-01', 'castle', 1, 30, ''), ('2030-07-01', 'castle', 2, 12, '')");
        story.say("two rides start at the new castle station");
        story.say("minutes at the castle, already added up: " + Sql.one(db, "SELECT sum(minutes) FROM minutes_per_station WHERE station = 'castle'"));

        story.moment("ONE RIDE AT A TIME");
        Sql.run(db, "CREATE TABLE tiny (n UInt32) ENGINE = MergeTree ORDER BY n");
        Sql.run(db, "SYSTEM STOP MERGES tiny");
        for (int i = 0; i < 20; i++) {
            Sql.run(db, "INSERT INTO tiny VALUES (" + i + ")");
        }
        String parts = "SELECT count() FROM system.parts WHERE table = 'tiny' AND active";
        story.say("20 rides sent one by one leave pieces on disk: " + Sql.one(db, parts));
        Sql.run(db, "SYSTEM START MERGES tiny");
        Sql.run(db, "OPTIMIZE TABLE tiny FINAL");
        story.say("ClickHouse tidies up later, pieces left: " + Sql.one(db, parts));
    }

    /** Counts the monthly parts the query plan still wants to read. */
    private static String monthsRead(Connection db, String question) throws SQLException {
        return Sql.one(db, "SELECT uniqExact(substring(_part, 1, 6)) FROM (" + question.replace("count()", "_part") + ")");
    }
}
