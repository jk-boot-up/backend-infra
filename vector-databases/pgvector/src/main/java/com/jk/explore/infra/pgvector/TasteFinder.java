package com.jk.explore.infra.pgvector;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** A restaurant guide that knows which dishes taste alike. */
public final class TasteFinder {

    static final String IMAGE = "pgvector/pgvector:pg19";

    private TasteFinder() {
    }

    public static void main(String[] args) throws Exception {
        System.out.print(run());
    }

    public static String run() throws Exception {
        Story story = new Story();
        try (var server = Servers.local(IMAGE, 320, 5432).withEnv("POSTGRES_PASSWORD", "story-only")) {
            server.start();
            try (Connection db = Sql.connect("jdbc:postgresql://127.0.0.1:" + server.getMappedPort(5432) + "/postgres", "postgres", "story-only")) {
                taste(story, db);
            }
        }
        return story.text();
    }

    private static void taste(Story story, Connection db) throws SQLException {
        story.moment("A TASTE IN THREE NUMBERS");
        Sql.run(db, "CREATE EXTENSION vector");
        Sql.run(db, "CREATE TABLE dishes (name text PRIMARY KEY, meat boolean, taste vector(3))");
        Sql.run(db, """
                INSERT INTO dishes VALUES
                ('red curry',     true,  '[2, 9, 1]'), ('chili',         true,  '[1, 8, 2]'),
                ('lentil dal',    false, '[2, 7, 1]'), ('apple pie',     false, '[8, 1, 5]'),
                ('ice cream',     false, '[9, 0, 0]'), ('fried chicken', true,  '[1, 4, 9]')
                """);
        story.say("sweet, spicy, crunchy");
        Sql.rows(db, "SELECT rpad(name, 13), taste FROM dishes ORDER BY name").forEach(story::say);

        story.moment("\"I LIKED THE CURRY\"");
        story.say("closest: " + Sql.rows(db, """
                SELECT name FROM dishes WHERE name <> 'red curry'
                ORDER BY taste <-> (SELECT taste FROM dishes WHERE name = 'red curry') LIMIT 2
                """));

        story.moment("SIMILAR, BUT NO MEAT");
        story.say("closest without meat: " + Sql.rows(db, """
                SELECT name FROM dishes WHERE NOT meat
                ORDER BY taste <-> (SELECT taste FROM dishes WHERE name = 'red curry') LIMIT 1
                """));

        story.moment("FAR AWAY OR ANOTHER DIRECTION?");
        Sql.run(db, "INSERT INTO dishes VALUES ('mild curry', true, '[1, 4.5, 0.5]')");
        story.say("a mild curry is the same taste, only half as strong");
        story.say("distance to red curry: " + Sql.one(db, compare("<->")) + "  (looks different)");
        story.say("angle to red curry:    " + Sql.one(db, compare("<=>")) + "  (the same kind of taste)");

        story.moment("FIFTY THOUSAND DISHES");
        Sql.run(db, "CREATE TABLE menu (id int PRIMARY KEY, taste vector(3))");
        Sql.run(db, "SELECT setseed(0.5)");
        Sql.run(db, "INSERT INTO menu SELECT n, ARRAY[random() * 10, random() * 10, random() * 10]::vector(3) FROM generate_series(1, 50000) AS n");
        Sql.run(db, "ANALYZE menu");
        String nearest = "SELECT id FROM menu ORDER BY taste <-> '[2, 9, 1]' LIMIT 20";
        Set<String> exact = new HashSet<>(Sql.rows(db, nearest));
        story.say("without an index: " + plan(db, nearest));
        Sql.run(db, "SET maintenance_work_mem = '128MB'");
        Sql.run(db, "SET max_parallel_maintenance_workers = 0");
        Sql.run(db, "CREATE INDEX ON menu USING hnsw (taste vector_l2_ops)");
        story.say("with an index:    " + plan(db, nearest));
        List<String> quick = Sql.rows(db, nearest);
        exact.retainAll(quick);
        story.say("at least 18 of the 20 true neighbours are found: " + (exact.size() >= 18));

        story.moment("A GUEST'S OWN TASTE");
        story.say("someone liked apple pie and ice cream, their taste: "
                + Sql.one(db, "SELECT avg(taste) FROM dishes WHERE name IN ('apple pie', 'ice cream')"));
        Sql.run(db, "INSERT INTO dishes VALUES ('honey cake', false, '[8.5, 0, 3]')");
        story.say("a new dish for them: " + Sql.one(db, """
                SELECT name FROM dishes WHERE name NOT IN ('apple pie', 'ice cream')
                ORDER BY taste <-> (SELECT avg(taste) FROM dishes WHERE name IN ('apple pie', 'ice cream')) LIMIT 1
                """));
    }

    private static String compare(String operator) {
        return "SELECT round((a.taste " + operator + " b.taste)::numeric, 2) FROM dishes a, dishes b WHERE a.name = 'red curry' AND b.name = 'mild curry'";
    }

    private static String plan(Connection db, String question) throws SQLException {
        return String.join(" ", Sql.rows(db, "EXPLAIN " + question)).contains("Index Scan") ? "walks from neighbour to neighbour" : "measures every dish";
    }
}
