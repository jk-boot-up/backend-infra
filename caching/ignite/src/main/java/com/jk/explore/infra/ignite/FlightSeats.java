package com.jk.explore.infra.ignite;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.logging.Level;
import java.util.logging.Logger;
import org.apache.ignite.client.IgniteClient;
import org.apache.ignite.table.KeyValueView;
import org.apache.ignite.table.Tuple;
import org.apache.ignite.tx.Transaction;
import org.testcontainers.containers.GenericContainer;
import org.testcontainers.containers.wait.strategy.Wait;

/** An airline sells the seats of one flight. */
public final class FlightSeats {

    static final String IMAGE = "apacheignite/ignite:3.1.0";
    private static final Logger LOG = Logger.getLogger("org.apache.ignite");

    private FlightSeats() {
    }

    public static void main(String[] args) throws Exception {
        System.out.print(run());
    }

    public static String run() throws Exception {
        LOG.setLevel(Level.SEVERE);
        Story story = new Story();
        try (var server = Servers.local(IMAGE, 900, 10800, 10300)) {
            server.withEnv("JVM_MAX_MEM", "384m").withEnv("JVM_MIN_MEM", "128m");
            server.waitingFor(Wait.forHttp("/management/v1/node/state").forPort(10300)
                    .withStartupTimeout(Duration.ofMinutes(2)));
            server.start();
            formCluster(server);
            try (IgniteClient ignite = connect(server)) {
                sell(story, ignite);
            }
        }
        return story.text();
    }

    private static void sell(Story story, IgniteClient ignite) {
        var sql = ignite.sql();
        story.moment("THE SEAT MAP");
        sql.executeScript("""
                CREATE TABLE seats (seat VARCHAR PRIMARY KEY, class VARCHAR, price INT, passenger VARCHAR);
                CREATE TABLE meals (seat VARCHAR PRIMARY KEY, meal VARCHAR, price INT);
                INSERT INTO seats VALUES ('1A', 'business', 400, NULL), ('1B', 'business', 400, 'Ada'),
                                         ('20C', 'economy', 90, 'Raj'), ('20D', 'economy', 90, NULL);
                INSERT INTO meals VALUES ('1B', 'fish', 0), ('20C', 'pasta', 12);
                """);
        try (var rows = sql.execute((Transaction) null, "SELECT seat, class, price FROM seats WHERE passenger IS NULL ORDER BY seat")) {
            rows.forEachRemaining(r -> story.say("free: " + r.stringValue("seat") + ", " + r.stringValue("class") + ", " + r.intValue("price")));
        }

        story.moment("ONE ROW, TWO DOORS");
        KeyValueView<Tuple, Tuple> seats = ignite.tables().table("seats").keyValueView();
        Tuple found = seats.get(null, seat("20C"));
        story.say("asked by its key, seat 20C belongs to: " + found.stringValue("passenger"));
        try (var rows = sql.execute((Transaction) null, "SELECT passenger FROM seats WHERE seat = ?", "20C")) {
            story.say("asked with SQL, seat 20C belongs to: " + rows.next().stringValue("passenger"));
        }

        story.moment("A REPORT FOR THE OFFICE");
        try (var rows = sql.execute((Transaction) null, """
                SELECT s.class AS travel_class, COUNT(*) AS sold, SUM(s.price + m.price) AS income
                FROM seats s JOIN meals m ON m.seat = s.seat
                WHERE s.passenger IS NOT NULL GROUP BY s.class ORDER BY s.class
                """)) {
            rows.forEachRemaining(r -> story.say(r.stringValue("travel_class") + ": sold " + r.longValue("sold") + ", income " + r.longValue("income")));
        }

        story.moment("TWO PASSENGERS, ONE SEAT");
        story.say("Yuki asks for 20D: " + book(ignite, seats, "20D", "Yuki"));
        story.say("Ben asks for 20D: " + book(ignite, seats, "20D", "Ben"));

        story.moment("THE CARD IS DECLINED");
        Transaction attempt = ignite.transactions().begin();
        sql.execute(attempt, "UPDATE seats SET passenger = 'Ben' WHERE seat = '1A'").close();
        sql.execute(attempt, "INSERT INTO meals VALUES ('1A', 'steak', 0)").close();
        attempt.rollback();
        story.say("Ben took seat 1A and ordered steak, then his card was declined");
        story.say("seat 1A belongs to: " + seats.get(null, seat("1A")).stringValue("passenger") + " (nobody)");
        try (var rows = sql.execute((Transaction) null, "SELECT COUNT(*) AS n FROM meals WHERE seat = '1A'")) {
            story.say("meals ordered for 1A: " + rows.next().longValue("n"));
        }
    }

    /** Looks and books inside one transaction, so nobody can slip in between. */
    private static String book(IgniteClient ignite, KeyValueView<Tuple, Tuple> seats, String seat, String passenger) {
        return ignite.transactions().runInTransaction(tx -> {
            Tuple row = seats.get(tx, seat(seat));
            if (row.stringValue("passenger") != null) {
                return "sorry, taken by " + row.stringValue("passenger");
            }
            seats.put(tx, seat(seat), row.set("passenger", passenger));
            return "BOOKED";
        });
    }

    private static Tuple seat(String seat) {
        return Tuple.create().set("seat", seat);
    }

    /** A new Ignite server waits to be told which cluster it belongs to. */
    private static void formCluster(GenericContainer<?> server) throws Exception {
        try (HttpClient http = HttpClient.newHttpClient()) {
            HttpRequest request = HttpRequest.newBuilder(URI.create(
                            "http://127.0.0.1:" + server.getMappedPort(10300) + "/management/v1/cluster/init"))
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString("{\"metaStorageNodes\":[\"defaultNode\"],\"clusterName\":\"airline\"}"))
                    .build();
            HttpResponse<String> answer = http.send(request, HttpResponse.BodyHandlers.ofString());
            if (answer.statusCode() != 200) {
                throw new IllegalStateException("The cluster was not formed: " + answer.body());
            }
            HttpRequest state = HttpRequest.newBuilder(URI.create(
                    "http://127.0.0.1:" + server.getMappedPort(10300) + "/management/v1/cluster/state")).build();
            for (int attempt = 0; attempt < 120; attempt++) {
                if (http.send(state, HttpResponse.BodyHandlers.discarding()).statusCode() == 200) {
                    return;
                }
                Thread.sleep(500);
            }
            throw new IllegalStateException("The cluster did not start in a minute");
        }
    }

    private static IgniteClient connect(GenericContainer<?> server) {
        return IgniteClient.builder().addresses("127.0.0.1:" + server.getMappedPort(10800)).build();
    }
}
