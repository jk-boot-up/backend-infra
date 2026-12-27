package com.jk.explore.infra.mysql;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.CyclicBarrier;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

/** A week at a pizza place that takes orders online. */
public final class PizzaPlace {

    static final String IMAGE = "mysql:26.10.0";
    private static final int DEADLOCK = 1213;

    private PizzaPlace() {
    }

    public static void main(String[] args) throws Exception {
        System.out.print(run());
    }

    public static String run() throws Exception {
        Story story = new Story();
        try (var server = Servers.local(IMAGE, 400, 3306)
                .withEnv("MYSQL_ROOT_PASSWORD", "story-only").withEnv("MYSQL_DATABASE", "pizza")
                .withCommand("--innodb-buffer-pool-size=32M", "--performance-schema=OFF")) {
            server.start();
            String url = "jdbc:mysql://127.0.0.1:" + server.getMappedPort(3306) + "/pizza?allowPublicKeyRetrieval=true&useSSL=false";
            try (Connection db = Sql.connect(url, "root", "story-only"); Connection other = Sql.connect(url, "root", "story-only")) {
                orders(story, db);
                delivery(story, db);
                cooks(story, db, other);
                menu(story, db);
                week(story, db);
                customersOrders(story, db);
            }
        }
        return story.text();
    }

    private static void orders(Story story, Connection db) throws SQLException {
        story.moment("THE FIRST ORDERS");
        Sql.run(db, "CREATE TABLE customers (id INT AUTO_INCREMENT PRIMARY KEY, name VARCHAR(50) NOT NULL)");
        Sql.run(db, """
                CREATE TABLE orders (id INT AUTO_INCREMENT PRIMARY KEY, customer_id INT NOT NULL, pizza VARCHAR(50) NOT NULL,
                    CONSTRAINT belongs_to_customer FOREIGN KEY (customer_id) REFERENCES customers (id))
                """);
        Sql.run(db, "INSERT INTO customers (name) VALUES ('Sofia'), ('Mateo')");
        Sql.run(db, "INSERT INTO orders (customer_id, pizza) VALUES (1, 'margherita'), (2, 'funghi'), (1, 'diavola')");
        Sql.rows(db, "SELECT c.name, o.pizza FROM orders o JOIN customers c ON c.id = o.customer_id ORDER BY o.id").forEach(story::say);
        try {
            Sql.run(db, "INSERT INTO orders (customer_id, pizza) VALUES (99, 'mystery')");
        } catch (SQLException e) {
            story.say("an order for customer 99: REFUSED, there is no such customer");
        }
    }

    private static void delivery(Story story, Connection db) throws SQLException {
        story.moment("A DELIVERY OF TOMATOES");
        Sql.run(db, "CREATE TABLE stock (item VARCHAR(30) PRIMARY KEY, amount INT NOT NULL)");
        String deliver = "INSERT INTO stock VALUES (?, ?) AS new ON DUPLICATE KEY UPDATE amount = stock.amount + new.amount";
        Sql.run(db, deliver, "tomatoes", 20);
        story.say("20 tomatoes arrive, in stock: " + Sql.one(db, "SELECT amount FROM stock WHERE item = 'tomatoes'"));
        Sql.run(db, deliver, "tomatoes", 15);
        story.say("15 more arrive, in stock: " + Sql.one(db, "SELECT amount FROM stock WHERE item = 'tomatoes'"));
        Sql.run(db, deliver, "cheese", 10);
    }

    private static void cooks(Story story, Connection first, Connection second) throws Exception {
        story.moment("TWO COOKS WAIT FOR EACH OTHER");
        CyclicBarrier bothHoldOne = new CyclicBarrier(2);
        AtomicInteger stopped = new AtomicInteger();
        try (var kitchen = Executors.newFixedThreadPool(2)) {
            Callable<Void> luca = () -> cook(first, "tomatoes", "cheese", bothHoldOne, stopped);
            Callable<Void> nina = () -> cook(second, "cheese", "tomatoes", bothHoldOne, stopped);
            for (var done : kitchen.invokeAll(List.of(luca, nina))) {
                done.get();
            }
        }
        story.say("Luca holds the tomatoes and wants the cheese");
        story.say("Nina holds the cheese and wants the tomatoes");
        story.say("MySQL notices and sends back: " + stopped.get() + " cook, who then tries again");
        story.say("both pizzas are made, left: " + Sql.rows(first, "SELECT item, amount FROM stock ORDER BY item"));
    }

    private static Void cook(Connection db, String one, String two, CyclicBarrier bothHoldOne, AtomicInteger stopped) throws Exception {
        db.setAutoCommit(false);
        for (int attempt = 1; ; attempt++) {
            try {
                Sql.run(db, "UPDATE stock SET amount = amount - 1 WHERE item = ?", one);
                if (attempt == 1) {
                    bothHoldOne.await(20, TimeUnit.SECONDS);
                }
                Sql.run(db, "UPDATE stock SET amount = amount - 1 WHERE item = ?", two);
                db.commit();
                db.setAutoCommit(true);
                return null;
            } catch (SQLException e) {
                db.rollback();
                if (e.getErrorCode() != DEADLOCK) {
                    throw e;
                }
                stopped.incrementAndGet();
            }
        }
    }

    private static void menu(Story story, Connection db) throws SQLException {
        story.moment("SEARCHING THE MENU");
        Sql.run(db, "CREATE TABLE menu (pizza VARCHAR(50) PRIMARY KEY, description TEXT NOT NULL, FULLTEXT (description))");
        Sql.run(db, """
                INSERT INTO menu VALUES ('margherita', 'tomato, mozzarella and fresh basil'),
                    ('funghi', 'mushrooms, mozzarella and garlic'), ('diavola', 'spicy salami and tomato')
                """);
        String search = "SELECT pizza FROM menu WHERE MATCH (description) AGAINST (? IN BOOLEAN MODE) ORDER BY pizza";
        story.say("a guest types \"mushrooms\": " + Sql.rows(db, search, "mushrooms"));
        story.say("a guest wants tomato, but no salami: " + Sql.rows(db, search, "+tomato -salami"));
    }

    private static void week(Story story, Connection db) throws SQLException {
        story.moment("PIZZA OF THE WEEK");
        Sql.run(db, "INSERT INTO orders (customer_id, pizza) VALUES (2, 'diavola'), (2, 'diavola'), (1, 'funghi')");
        for (String row : Sql.rows(db, """
                SELECT RANK() OVER (ORDER BY COUNT(*) DESC) AS place, pizza, COUNT(*) FROM orders GROUP BY pizza ORDER BY place, pizza
                """)) {
            story.say(row);
        }
    }

    private static void customersOrders(Story story, Connection db) throws SQLException {
        story.moment("FINDING ONE ORDER");
        Sql.run(db, "SET SESSION cte_max_recursion_depth = 60000");
        Sql.run(db, "CREATE TABLE old_orders (id INT PRIMARY KEY, phone VARCHAR(20) NOT NULL)");
        Sql.run(db, """
                INSERT INTO old_orders WITH RECURSIVE n (i) AS (SELECT 1 UNION ALL SELECT i + 1 FROM n WHERE i < 50000)
                SELECT i, CONCAT('555-', i) FROM n
                """);
        story.say("50000 old orders, looking for one phone number");
        story.say("without an index: " + plan(db));
        Sql.run(db, "CREATE INDEX by_phone ON old_orders (phone)");
        story.say("with an index:    " + plan(db));
    }

    private static String plan(Connection db) throws SQLException {
        String plan = String.join(" ", Sql.rows(db, "EXPLAIN FORMAT=TREE SELECT * FROM old_orders WHERE phone = '555-4711'"));
        return plan.toLowerCase().contains("by_phone") ? "goes straight to the row" : "reads the whole table";
    }
}
