package com.jk.explore.infra.debezium;

import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;

/** A second-hand shop whose website hears about every change in the old till's database. */
public final class SecondHandShop {

    static final String IMAGE = "postgres:18.6-alpine";

    private SecondHandShop() {
    }

    public static void main(String[] args) throws Exception {
        System.out.print(run());
    }

    public static String run() throws Exception {
        Story story = new Story();
        Path place = Files.createTempFile("place-in-the-diary", ".dat");
        Files.delete(place);
        try (var server = Servers.local(IMAGE, 192, 5432).withEnv("POSTGRES_PASSWORD", "story-only")
                .withCommand("postgres", "-c", "wal_level=logical")) {
            server.start();
            int port = server.getMappedPort(5432);
            try (Connection till = Sql.connect("jdbc:postgresql://127.0.0.1:" + port + "/postgres", "postgres", "story-only")) {
                Sql.run(till, "CREATE TABLE things (id int PRIMARY KEY, name text, price int, sold boolean NOT NULL DEFAULT false)");
                Sql.run(till, "ALTER TABLE things REPLICA IDENTITY FULL");
                Sql.run(till, "INSERT INTO things VALUES (1, 'bicycle', 80), (2, 'radio', 15)");

                try (ChangeReader website = new ChangeReader(port, place)) {
                    story.moment("WHAT IS ALREADY THERE");
                    story.say(website.next());
                    story.say(website.next());

                    story.moment("SOMETHING IS SOLD");
                    Sql.run(till, "INSERT INTO things VALUES (3, 'lamp', 20)");
                    story.say(website.next());
                    Sql.run(till, "UPDATE things SET price = 70 WHERE id = 1");
                    story.say(website.next());
                    Sql.run(till, "UPDATE things SET sold = true WHERE id = 1");
                    story.say(website.next());

                    story.moment("SOMETHING IS THROWN AWAY");
                    Sql.run(till, "DELETE FROM things WHERE id = 2");
                    story.say(website.next());

                    story.moment("\"NEVER MIND\"");
                    till.setAutoCommit(false);
                    Sql.run(till, "INSERT INTO things VALUES (4, 'mistake', 1)");
                    till.rollback();
                    till.setAutoCommit(true);
                    Sql.run(till, "INSERT INTO things VALUES (5, 'mirror', 35)");
                    story.say("the till types \"mistake\", undoes it, and types \"mirror\"");
                    story.say(website.next());
                    Thread.sleep(500);
                }

                story.moment("THE WEBSITE TAKES A NAP");
                Sql.run(till, "UPDATE things SET sold = true WHERE id = 3");
                Sql.run(till, "INSERT INTO things VALUES (6, 'chess set', 12)");
                story.say("two changes happen while the website is switched off");
                try (ChangeReader website = new ChangeReader(port, place)) {
                    story.say(website.next());
                    story.say(website.next());
                }
            }
        } finally {
            Files.deleteIfExists(place);
        }
        return story.text();
    }
}
