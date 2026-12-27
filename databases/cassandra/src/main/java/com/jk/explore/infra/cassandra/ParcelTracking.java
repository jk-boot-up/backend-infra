package com.jk.explore.infra.cassandra;

import com.datastax.oss.driver.api.core.CqlSession;
import com.datastax.oss.driver.api.core.cql.Row;
import com.datastax.oss.driver.api.core.config.DefaultDriverOption;
import com.datastax.oss.driver.api.core.config.DriverConfigLoader;
import com.datastax.oss.driver.api.core.servererrors.InvalidQueryException;
import java.net.InetSocketAddress;
import java.time.Duration;
import java.util.List;
import org.testcontainers.containers.GenericContainer;
import org.testcontainers.containers.wait.strategy.Wait;

/** A parcel company that scans every parcel on its way. */
public final class ParcelTracking {

    static final String IMAGE = "cassandra:5.0.9";

    private ParcelTracking() {
    }

    public static void main(String[] args) throws Exception {
        System.out.print(run());
    }

    public static String run() throws Exception {
        Story story = new Story();
        try (var server = Servers.local(IMAGE, 900, 9042)
                .withEnv("MAX_HEAP_SIZE", "320M").withEnv("HEAP_NEWSIZE", "80M")
                .withEnv("JVM_EXTRA_OPTS", "-Dcassandra.skip_wait_for_gossip_to_settle=0 -Dcassandra.initial_token=0")
                .withEnv("CASSANDRA_NUM_TOKENS", "1")
                .waitingFor(Wait.forLogMessage(".*Starting listening for CQL clients.*", 1).withStartupTimeout(Duration.ofMinutes(2)))) {
            server.start();
            try (CqlSession db = connect(server)) {
                track(story, db);
            }
        }
        return story.text();
    }

    private static void track(Story story, CqlSession db) throws InterruptedException {
        db.execute("CREATE KEYSPACE parcels WITH replication = {'class': 'SimpleStrategy', 'replication_factor': 1}");
        db.execute("USE parcels");

        story.moment("EVERY SCAN IS A ROW");
        db.execute("""
                CREATE TABLE scans_by_parcel (parcel text, hour int, place text, PRIMARY KEY (parcel, hour))
                WITH CLUSTERING ORDER BY (hour DESC)
                """);
        var scan = db.prepare("INSERT INTO scans_by_parcel (parcel, hour, place) VALUES (?, ?, ?)");
        db.execute(scan.bind("P-100", 8, "Lyon depot"));
        db.execute(scan.bind("P-100", 21, "Paris hub"));
        db.execute(scan.bind("P-100", 14, "on the motorway"));
        db.execute(scan.bind("P-200", 9, "Nice depot"));
        story.say("scans arrive in any order, parcel P-100 reads newest first:");
        for (Row row : db.execute("SELECT hour, place FROM scans_by_parcel WHERE parcel = 'P-100'")) {
            story.say("  hour " + row.getInt("hour") + ": " + row.getString("place"));
        }

        story.moment("\"WHERE IS MY PARCEL?\"");
        story.say("P-100 is at: " + db.execute("SELECT place FROM scans_by_parcel WHERE parcel = 'P-100' LIMIT 1").one().getString("place"));

        story.moment("THE WRONG QUESTION");
        try {
            db.execute("SELECT parcel FROM scans_by_parcel WHERE place = 'Paris hub'");
        } catch (InvalidQueryException e) {
            story.say("\"which parcels are in the Paris hub?\" REFUSED: every server would have to search all its rows");
        }

        story.moment("A SECOND TABLE FOR A SECOND QUESTION");
        db.execute("CREATE TABLE parcels_by_place (place text, parcel text, PRIMARY KEY (place, parcel))");
        for (String parcel : List.of("P-100", "P-300")) {
            db.execute("INSERT INTO parcels_by_place (place, parcel) VALUES ('Paris hub', ?)", parcel);
        }
        story.say("in the Paris hub: " + db.execute("SELECT parcel FROM parcels_by_place WHERE place = 'Paris hub'").all().stream()
                .map(r -> r.getString("parcel")).toList());

        story.moment("TWO DRIVERS, ONE PARCEL");
        db.execute("CREATE TABLE driver_of_parcel (parcel text PRIMARY KEY, driver text)");
        String take = "INSERT INTO driver_of_parcel (parcel, driver) VALUES ('P-100', ?) IF NOT EXISTS";
        story.say("Marc takes P-100: " + (db.execute(take, "Marc").wasApplied() ? "it is yours" : "too late"));
        story.say("Lea takes P-100: " + (db.execute(take, "Lea").wasApplied() ? "it is yours" : "too late"));

        story.moment("A CODE THAT EXPIRES");
        db.execute("CREATE TABLE door_codes (parcel text PRIMARY KEY, code text)");
        db.execute("INSERT INTO door_codes (parcel, code) VALUES ('P-100', '4711') USING TTL 2");
        story.say("the code for the locker: " + db.execute("SELECT code FROM door_codes WHERE parcel = 'P-100'").one().getString("code"));
        Thread.sleep(3200);
        story.say("when its time is up, codes found: " + db.execute("SELECT code FROM door_codes WHERE parcel = 'P-100'").all().size());

        story.moment("COUNTING SCANS");
        db.execute("CREATE TABLE scan_count (place text PRIMARY KEY, scans counter)");
        for (int i = 0; i < 25; i++) {
            db.execute("UPDATE scan_count SET scans = scans + 1 WHERE place = 'Paris hub'");
        }
        story.say("scans in the Paris hub: " + db.execute("SELECT scans FROM scan_count WHERE place = 'Paris hub'").one().getLong("scans"));
    }

    private static CqlSession connect(GenericContainer<?> server) {
        return CqlSession.builder()
                .addContactPoint(new InetSocketAddress("127.0.0.1", server.getMappedPort(9042)))
                .withLocalDatacenter("datacenter1")
                .withConfigLoader(DriverConfigLoader.programmaticBuilder()
                        .withDuration(DefaultDriverOption.REQUEST_TIMEOUT, Duration.ofSeconds(20))
                        .withDuration(DefaultDriverOption.CONNECTION_INIT_QUERY_TIMEOUT, Duration.ofSeconds(20)).build())
                .build();
    }
}
