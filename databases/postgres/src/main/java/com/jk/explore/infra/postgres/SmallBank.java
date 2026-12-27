package com.jk.explore.infra.postgres;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import java.util.concurrent.Executors;

/** One day at a small bank. */
public final class SmallBank {

    static final String IMAGE = "postgres:19.0-alpine";

    private SmallBank() {
    }

    public static void main(String[] args) throws Exception {
        System.out.print(run());
    }

    public static String run() throws Exception {
        Story story = new Story();
        try (var server = Servers.local(IMAGE, 192, 5432).withEnv("POSTGRES_PASSWORD", "story-only")) {
            server.start();
            String url = "jdbc:postgresql://127.0.0.1:" + server.getMappedPort(5432) + "/postgres";
            try (Connection bank = Sql.connect(url, "postgres", "story-only");
                    Connection other = Sql.connect(url, "postgres", "story-only")) {
                accounts(story, bank);
                transfer(story, bank);
                cashMachines(story, bank, other);
                onePayment(story, bank);
                statement(story, bank);
                notes(story, bank);
                letters(story, bank, other);
            }
        }
        return story.text();
    }

    private static void accounts(Story story, Connection bank) throws SQLException {
        story.moment("TWO ACCOUNTS");
        Sql.run(bank, "CREATE TABLE accounts (owner text PRIMARY KEY, balance int NOT NULL CHECK (balance >= 0))");
        Sql.run(bank, "INSERT INTO accounts VALUES ('Anna', 100), ('Bruno', 50)");
        Sql.rows(bank, "SELECT owner, balance FROM accounts ORDER BY owner").forEach(story::say);
        try {
            Sql.run(bank, "UPDATE accounts SET balance = balance - 500 WHERE owner = 'Anna'");
        } catch (SQLException e) {
            story.say("Anna tries to take out 500: REFUSED, a balance may not go below zero");
        }
    }

    private static void transfer(Story story, Connection bank) throws SQLException {
        story.moment("MONEY MOVES");
        story.say("Bruno sends 80 to Anna: " + send(bank, "Bruno", "Anna", 80));
        Sql.rows(bank, "SELECT owner, balance FROM accounts ORDER BY owner").forEach(story::say);
        story.say("Anna sends 30 to Bruno: " + send(bank, "Anna", "Bruno", 30));
        Sql.rows(bank, "SELECT owner, balance FROM accounts ORDER BY owner").forEach(story::say);
    }

    /** Adds first and takes second on purpose: when taking fails, the adding must be undone too. */
    private static String send(Connection bank, String from, String to, int amount) throws SQLException {
        bank.setAutoCommit(false);
        try {
            Sql.run(bank, "UPDATE accounts SET balance = balance + ? WHERE owner = ?", amount, to);
            Sql.run(bank, "UPDATE accounts SET balance = balance - ? WHERE owner = ?", amount, from);
            bank.commit();
            return "DONE";
        } catch (SQLException e) {
            bank.rollback();
            return "NOT ENOUGH MONEY, everything undone";
        } finally {
            bank.setAutoCommit(true);
        }
    }

    private static void cashMachines(Story story, Connection first, Connection second) throws Exception {
        story.moment("TWO CASH MACHINES");
        Sql.run(first, "UPDATE accounts SET balance = 100 WHERE owner = 'Anna'");
        int seenByFirst = Integer.parseInt(Sql.one(first, "SELECT balance FROM accounts WHERE owner = 'Anna'"));
        int seenBySecond = Integer.parseInt(Sql.one(second, "SELECT balance FROM accounts WHERE owner = 'Anna'"));
        Sql.run(first, "UPDATE accounts SET balance = ? WHERE owner = 'Anna'", seenByFirst - 10);
        Sql.run(second, "UPDATE accounts SET balance = ? WHERE owner = 'Anna'", seenBySecond - 20);
        story.say("Anna has 100, takes 10 here and 20 there at the same moment");
        story.say("look, then write: " + Sql.one(first, "SELECT balance FROM accounts WHERE owner = 'Anna'") + "  <- WRONG, 10 went missing");

        Sql.run(first, "UPDATE accounts SET balance = 100 WHERE owner = 'Anna'");
        first.setAutoCommit(false);
        int locked = Integer.parseInt(Sql.one(first, "SELECT balance FROM accounts WHERE owner = 'Anna' FOR UPDATE"));
        try (var machine = Executors.newSingleThreadExecutor()) {
            var waiting = machine.submit(() -> {
                second.setAutoCommit(false);
                int seen = Integer.parseInt(Sql.one(second, "SELECT balance FROM accounts WHERE owner = 'Anna' FOR UPDATE"));
                Sql.run(second, "UPDATE accounts SET balance = ? WHERE owner = 'Anna'", seen - 20);
                second.commit();
                second.setAutoCommit(true);
                return seen;
            });
            Thread.sleep(300);
            story.say("lock the row first: the second machine is waiting: " + !waiting.isDone());
            Sql.run(first, "UPDATE accounts SET balance = ? WHERE owner = 'Anna'", locked - 10);
            first.commit();
            first.setAutoCommit(true);
            story.say("then it sees the new balance: " + waiting.get());
        }
        story.say("with the lock: " + Sql.one(first, "SELECT balance FROM accounts WHERE owner = 'Anna'"));
    }

    private static void onePayment(Story story, Connection bank) throws SQLException {
        story.moment("FINDING ONE PAYMENT");
        Sql.run(bank, "CREATE TABLE payments (id int PRIMARY KEY, reference text NOT NULL, amount int NOT NULL)");
        Sql.run(bank, "INSERT INTO payments SELECT n, 'ref-' || n, n % 90 + 10 FROM generate_series(1, 200000) AS n");
        Sql.run(bank, "ANALYZE payments");
        story.say("200000 payments, looking for one reference");
        story.say("without an index: " + plan(bank));
        Sql.run(bank, "CREATE INDEX payments_by_reference ON payments (reference)");
        story.say("with an index:    " + plan(bank));
    }

    private static String plan(Connection bank) throws SQLException {
        String plan = String.join(" ", Sql.rows(bank, "EXPLAIN SELECT * FROM payments WHERE reference = 'ref-4711'"));
        return plan.contains("Index Scan") ? "goes straight to the row (Index Scan)" : "reads the whole table (Seq Scan)";
    }

    private static void statement(Story story, Connection bank) throws SQLException {
        story.moment("A BANK STATEMENT");
        Sql.run(bank, "CREATE TABLE entries (day int, note text, amount int)");
        Sql.run(bank, "INSERT INTO entries VALUES (1, 'salary', 900), (3, 'rent', -500), (4, 'food', -60), (9, 'refund', 20)");
        for (String row : Sql.rows(bank, """
                SELECT 'day ' || day, rpad(note, 7), lpad(amount::text, 5), 'balance ' || sum(amount) OVER (ORDER BY day)
                FROM entries ORDER BY day
                """)) {
            story.say(row);
        }
    }

    private static void notes(Story story, Connection bank) throws SQLException {
        story.moment("NOTES OF ANY SHAPE");
        Sql.run(bank, "CREATE TABLE customers (name text PRIMARY KEY, details jsonb NOT NULL)");
        Sql.run(bank, """
                INSERT INTO customers VALUES
                ('Anna',  '{"city": "Oslo", "pets": ["cat"]}'),
                ('Bruno', '{"city": "Rome", "company": {"name": "Bakery", "staff": 4}}'),
                ('Chloe', '{"city": "Oslo"}')
                """);
        Sql.run(bank, "CREATE INDEX customers_details ON customers USING gin (details)");
        story.say("customers in Oslo: " + Sql.rows(bank, "SELECT name FROM customers WHERE details @> '{\"city\": \"Oslo\"}' ORDER BY name"));
        story.say("Bruno's company: " + Sql.one(bank, "SELECT details -> 'company' ->> 'name' FROM customers WHERE name = 'Bruno'"));
    }

    private static void letters(Story story, Connection clerk, Connection colleague) throws SQLException {
        story.moment("CLERKS SHARE THE LETTERS");
        Sql.run(clerk, "CREATE TABLE letters (id int PRIMARY KEY, done boolean NOT NULL DEFAULT false)");
        Sql.run(clerk, "INSERT INTO letters SELECT n FROM generate_series(1, 4) AS n");
        String take = """
                UPDATE letters SET done = true WHERE id IN (
                    SELECT id FROM letters WHERE NOT done ORDER BY id LIMIT 2 FOR UPDATE SKIP LOCKED)
                RETURNING id
                """;
        clerk.setAutoCommit(false);
        colleague.setAutoCommit(false);
        List<String> mine = Sql.rows(clerk, take).stream().sorted().toList();
        List<String> theirs = Sql.rows(colleague, take).stream().sorted().toList();
        clerk.commit();
        colleague.commit();
        clerk.setAutoCommit(true);
        colleague.setAutoCommit(true);
        story.say("the first clerk takes letters " + mine);
        story.say("the second clerk, at the same time, takes " + theirs);
        story.say("letters left: " + Sql.one(clerk, "SELECT count(*) FROM letters WHERE NOT done"));
    }
}
