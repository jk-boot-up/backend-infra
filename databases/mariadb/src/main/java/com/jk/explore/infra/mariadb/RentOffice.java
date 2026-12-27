package com.jk.explore.infra.mariadb;

import java.sql.Connection;
import java.sql.SQLException;

/** An office that rents out flats, and a table that never forgets. */
public final class RentOffice {

    static final String IMAGE = "mariadb:13.1.2";

    private RentOffice() {
    }

    public static void main(String[] args) throws Exception {
        System.out.print(run());
    }

    public static String run() throws Exception {
        Story story = new Story();
        try (var server = Servers.local(IMAGE, 256, 3306)
                .withEnv("MARIADB_ROOT_PASSWORD", "story-only").withEnv("MARIADB_DATABASE", "rent")) {
            server.start();
            String url = "jdbc:mariadb://127.0.0.1:" + server.getMappedPort(3306) + "/rent";
            try (Connection db = Sql.connect(url, "root", "story-only")) {
                rents(story, db);
                contracts(story, db);
            }
        }
        return story.text();
    }

    private static void rents(Story story, Connection db) throws SQLException, InterruptedException {
        story.moment("THE RENT GOES UP");
        Sql.run(db, "CREATE TABLE flats (flat VARCHAR(10) PRIMARY KEY, rent INT NOT NULL) WITH SYSTEM VERSIONING");
        Sql.run(db, "INSERT INTO flats VALUES ('A1', 700), ('B2', 850)");
        String spring = now(db);
        Sql.run(db, "UPDATE flats SET rent = 750 WHERE flat = 'A1'");
        String summer = now(db);
        story.say("flat A1 was 700, now it is " + Sql.one(db, "SELECT rent FROM flats WHERE flat = 'A1'"));

        story.moment("\"WHAT WAS IT BEFORE?\"");
        String then = "SELECT rent FROM flats FOR SYSTEM_TIME AS OF TIMESTAMP '%s' WHERE flat = 'A1'";
        story.say("the table as it was in spring: " + Sql.one(db, then.formatted(spring)));
        story.say("the table as it was in summer: " + Sql.one(db, then.formatted(summer)));

        story.moment("A FLAT IS DELETED BY MISTAKE");
        Sql.run(db, "DELETE FROM flats WHERE flat = 'B2'");
        story.say("flats in the list: " + Sql.rows(db, "SELECT flat FROM flats ORDER BY flat"));
        Sql.run(db, "INSERT INTO flats SELECT flat, rent FROM flats FOR SYSTEM_TIME AS OF TIMESTAMP '" + summer + "' WHERE flat = 'B2'");
        story.say("copied back from the past: " + Sql.rows(db, "SELECT flat, rent FROM flats ORDER BY flat"));

        story.moment("THE HISTORY OF ONE FLAT");
        Sql.run(db, "UPDATE flats SET rent = 780 WHERE flat = 'A1'");
        story.say("flat A1 over time: " + String.join(", ", Sql.rows(db, "SELECT rent FROM flats FOR SYSTEM_TIME ALL WHERE flat = 'A1' ORDER BY ROW_START")));
    }

    /** The server's own time, with a small pause on both sides so that each change has its own moment. */
    private static String now(Connection db) throws SQLException, InterruptedException {
        Thread.sleep(20);
        String now = Sql.one(db, "SELECT NOW(6)");
        Thread.sleep(20);
        return now;
    }

    private static void contracts(Story story, Connection db) throws SQLException {
        story.moment("NUMBERING THE CONTRACTS");
        Sql.run(db, "CREATE SEQUENCE contract_number START WITH 1001");
        Sql.run(db, "CREATE TABLE flat_contracts (number INT PRIMARY KEY DEFAULT NEXTVAL(contract_number), tenant VARCHAR(30))");
        Sql.run(db, "CREATE TABLE garage_contracts (number INT PRIMARY KEY DEFAULT NEXTVAL(contract_number), tenant VARCHAR(30))");

        story.say("a flat for Iris, contract " + Sql.one(db, "INSERT INTO flat_contracts (tenant) VALUES ('Iris') RETURNING number"));
        story.say("a garage for Hugo, contract " + Sql.one(db, "INSERT INTO garage_contracts (tenant) VALUES ('Hugo') RETURNING number"));
        story.say("a flat for Pia, contract " + Sql.one(db, "INSERT INTO flat_contracts (tenant) VALUES ('Pia') RETURNING number"));

        story.moment("ASKING WHILE WRITING");
        story.say("Hugo leaves, and the same step says what was removed: "
                + Sql.rows(db, "DELETE FROM garage_contracts WHERE tenant = 'Hugo' RETURNING number, tenant"));
    }
}
