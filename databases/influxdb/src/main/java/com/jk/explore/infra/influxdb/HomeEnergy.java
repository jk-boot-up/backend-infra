package com.jk.explore.infra.influxdb;

import com.influxdb.v3.client.InfluxDBClient;
import com.influxdb.v3.client.Point;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;
import org.testcontainers.containers.GenericContainer;

/** A family that wants to know where its electricity goes. */
public final class HomeEnergy {

    static final String IMAGE = "influxdb:3.12.4-core";
    private static final Instant MIDNIGHT = Instant.parse("2030-01-15T00:00:00Z");

    private HomeEnergy() {
    }

    public static void main(String[] args) throws Exception {
        System.out.print(run());
    }

    public static String run() throws Exception {
        Story story = new Story();
        try (var server = Servers.local(IMAGE, 400, 8181)
                .withCommand("influxdb3", "serve", "--node-id=home", "--object-store=memory", "--without-auth", "--disable-telemetry-upload")) {
            server.start();
            try (InfluxDBClient db = connect(server)) {
                measure(story, db);
            }
        }
        return story.text();
    }

    private static void measure(Story story, InfluxDBClient db) {
        story.moment("THE METERS START SENDING");
        List<Point> points = new ArrayList<>();
        for (int minute = 0; minute < 180; minute++) {
            points.add(power("fridge", "kitchen", minute, 100));
            points.add(power("oven", "kitchen", minute, minute >= 60 && minute < 120 ? 2000 : 0));
            points.add(power("heating", "cellar", minute, 900));
        }
        db.writePoints(points);
        story.say("no table was made, 3 meters just sent their numbers");
        story.say("measurements stored: " + ask(db, "SELECT count(*) FROM power").getFirst());

        story.moment("WHAT A POINT LOOKS LIKE");
        story.say("sent: " + power("oven", "kitchen", 60, 2000).toLineProtocol());

        story.moment("WHO USES THE MOST");
        ask(db, "SELECT machine, room, avg(watts) FROM power GROUP BY machine, room ORDER BY avg(watts) DESC")
                .forEach(row -> story.say("machine, room, average watts:  " + row));

        story.moment("HOUR BY HOUR");
        ask(db, """
                SELECT to_char(date_bin(INTERVAL '1 hour', time), '%H:%M') AS hour, sum(watts) / 60
                FROM power GROUP BY hour ORDER BY hour
                """).forEach(row -> story.say("hour, watts for the whole house:  " + row));

        story.moment("A METER SENDS TWICE");
        db.writePoint(power("fridge", "kitchen", 0, 100));
        db.writePoint(power("fridge", "kitchen", 0, 100));
        story.say("the fridge repeats its first number two times, measurements stored: " + ask(db, "SELECT count(*) FROM power").getFirst());

        story.moment("A NEW KIND OF METER");
        db.writePoint(Point.measurement("power").setTag("machine", "solar").setTag("room", "roof")
                .setFloatField("watts", -400).setFloatField("sunshine", 0.8).setTimestamp(MIDNIGHT.plus(Duration.ofHours(12))));
        story.say("solar panels on the roof also report sunshine: " + ask(db, "SELECT sunshine FROM power WHERE machine = 'solar'").getFirst());
        story.say("older rows simply have none: " + ask(db, "SELECT count(*) FROM power WHERE sunshine IS NULL").getFirst());
    }

    private static Point power(String machine, String room, int minute, double watts) {
        return Point.measurement("power").setTag("machine", machine).setTag("room", room)
                .setFloatField("watts", watts).setTimestamp(MIDNIGHT.plus(Duration.ofMinutes(minute)));
    }

    private static List<String> ask(InfluxDBClient db, String sql) {
        try (var rows = db.query(sql)) {
            return rows.map(row -> Arrays.stream(row).map(String::valueOf).collect(Collectors.joining("  "))).toList();
        }
    }

    private static InfluxDBClient connect(GenericContainer<?> server) {
        return InfluxDBClient.getInstance("http://127.0.0.1:" + server.getMappedPort(8181), null, "home");
    }
}
