package com.jk.explore.infra.neo4j;

import java.util.List;
import java.util.Map;
import org.neo4j.driver.AuthTokens;
import org.neo4j.driver.Driver;
import org.neo4j.driver.GraphDatabase;
import org.neo4j.driver.Record;
import org.testcontainers.containers.wait.strategy.Wait;

/** A city's metro, stored as stations and the tracks between them. */
public final class CityMetro {

    static final String IMAGE = "neo4j:2026.11.0";

    private CityMetro() {
    }

    public static void main(String[] args) throws Exception {
        System.out.print(run());
    }

    public static String run() throws Exception {
        Story story = new Story();
        try (var server = Servers.local(IMAGE, 640, 7687)
                .withEnv("NEO4J_AUTH", "neo4j/story-only").withEnv("NEO4J_server_memory_heap_max__size", "256m")
                .withEnv("NEO4J_server_memory_heap_initial__size", "128m").withEnv("NEO4J_server_memory_pagecache_size", "32m")
                .withEnv("NEO4J_dbms_usage__report_enabled", "false")
                .waitingFor(Wait.forLogMessage(".*Started\\..*", 1).withStartupTimeout(java.time.Duration.ofMinutes(2)))) {
            server.start();
            try (Driver db = GraphDatabase.driver("bolt://127.0.0.1:" + server.getMappedPort(7687), AuthTokens.basic("neo4j", "story-only"))) {
                db.verifyConnectivity();
                metro(story, db);
            }
        }
        return story.text();
    }

    private static void metro(Story story, Driver db) {
        story.moment("DRAWING THE NETWORK");
        ask(db, "CREATE CONSTRAINT one_name FOR (s:Station) REQUIRE s.name IS UNIQUE");
        track(db, "Harbour", "Market", 2);
        track(db, "Market", "Castle", 3);
        track(db, "Castle", "Zoo", 15);
        track(db, "Market", "Park", 2);
        track(db, "Park", "University", 3);
        track(db, "University", "Zoo", 4);
        story.say("stations: " + count(db, "MATCH (s:Station) RETURN count(s) AS n"));
        story.say("tracks: " + count(db, "MATCH ()-[t:TRACK]->() RETURN count(t) AS n"));

        story.moment("FROM THE HARBOUR TO THE ZOO");
        Record fewest = ask(db, """
                MATCH p = SHORTEST 1 (:Station {name: 'Harbour'})-[:TRACK]-+(:Station {name: 'Zoo'})
                RETURN [s IN nodes(p) | s.name] AS way, reduce(m = 0, t IN relationships(p) | m + t.minutes) AS minutes
                """).getFirst();
        story.say("fewest stops: " + way(fewest));

        story.moment("THE QUICKEST WAY");
        String quickest = """
                MATCH p = (:Station {name: 'Harbour'})-[:TRACK*..8]-(:Station {name: 'Zoo'})
                WHERE none(s IN nodes(p) WHERE s.closed)
                RETURN [s IN nodes(p) | s.name] AS way, reduce(m = 0, t IN relationships(p) | m + t.minutes) AS minutes
                ORDER BY minutes LIMIT 1
                """;
        story.say("least time: " + way(ask(db, quickest).getFirst()));

        story.moment("A STATION IS CLOSED");
        ask(db, "MATCH (s:Station {name: 'Park'}) SET s.closed = true");
        story.say("Park is being repaired: " + way(ask(db, quickest).getFirst()));

        story.moment("DRAWING IT TWICE");
        track(db, "Harbour", "Market", 2);
        story.say("the same track is entered again, stations: " + count(db, "MATCH (s:Station) RETURN count(s) AS n")
                + ", tracks: " + count(db, "MATCH ()-[t:TRACK]->() RETURN count(t) AS n"));

        story.moment("THE BUSIEST CROSSING");
        Record busiest = ask(db, "MATCH (s:Station)-[t:TRACK]-() RETURN s.name AS name, count(t) AS lines ORDER BY lines DESC, name LIMIT 1").getFirst();
        story.say(busiest.get("name").asString() + ", with " + busiest.get("lines").asInt() + " tracks");

        story.moment("\"PEOPLE WHO WENT HERE ALSO WENT THERE\"");
        visits(db, "Eva", "Zoo", "Castle");
        visits(db, "Finn", "Zoo", "Castle", "Park");
        visits(db, "Gus", "Zoo");
        for (Record tip : ask(db, """
                MATCH (me:Person {name: 'Gus'})-[:VISITED]->()<-[:VISITED]-(other)-[:VISITED]->(tip)
                WHERE NOT (me)-[:VISITED]->(tip)
                RETURN tip.name AS place, count(DISTINCT other) AS people ORDER BY people DESC, place
                """)) {
            story.say("a tip for Gus: " + tip.get("place").asString() + " (liked by " + tip.get("people").asInt() + ")");
        }
    }

    private static String way(Record answer) {
        return String.join(" > ", answer.get("way").asList(v -> v.asString())) + ", " + answer.get("minutes").asInt() + " minutes";
    }

    /** MERGE finds what is there and creates only what is missing. */
    private static void track(Driver db, String from, String to, int minutes) {
        ask(db, "MERGE (a:Station {name: $from}) ON CREATE SET a.closed = false MERGE (b:Station {name: $to}) ON CREATE SET b.closed = false "
                + "MERGE (a)-[t:TRACK]->(b) SET t.minutes = $minutes", Map.of("from", from, "to", to, "minutes", minutes));
    }

    private static void visits(Driver db, String person, String... places) {
        ask(db, "MERGE (p:Person {name: $person}) WITH p UNWIND $places AS place MATCH (s:Station {name: place}) MERGE (p)-[:VISITED]->(s)",
                Map.of("person", person, "places", List.of(places)));
    }

    private static int count(Driver db, String question) {
        return ask(db, question).getFirst().get("n").asInt();
    }

    private static List<Record> ask(Driver db, String cypher) {
        return ask(db, cypher, Map.of());
    }

    private static List<Record> ask(Driver db, String cypher, Map<String, Object> values) {
        return db.executableQuery(cypher).withParameters(values).execute().records();
    }
}
