package com.jk.explore.infra.outbox;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/** The shelter's own database: the adoption book, and next to it the tray for outgoing letters. */
final class Shelter implements AutoCloseable {

    /** Thrown where the story needs the power to fail. */
    static final class PowerCut extends RuntimeException {
        private static final long serialVersionUID = 1L;
    }

    record Letter(long number, String text) {
    }

    private final Connection database;

    Shelter(String name) throws SQLException {
        database = DriverManager.getConnection("jdbc:h2:mem:" + name);
        try (Statement sql = database.createStatement()) {
            sql.execute("create table adoption (animal varchar(50) primary key)");
            sql.execute("create table outbox (number bigint generated always as identity primary key, "
                    + "text varchar(200) not null, sent boolean default false not null)");
        }
    }

    /** Only the book. Telling the vet is a separate step. */
    void writeAdoption(String animal) throws SQLException {
        insert("insert into adoption (animal) values (?)", animal);
    }

    /** Book and letter in one transaction: both are there afterwards, or neither. */
    void adopt(String animal, boolean powerFailsHalfway) throws SQLException {
        database.setAutoCommit(false);
        try {
            insert("insert into adoption (animal) values (?)", animal);
            if (powerFailsHalfway) {
                throw new PowerCut();
            }
            insert("insert into outbox (text) values (?)", animal + " has a new home");
            database.commit();
        } catch (SQLException | RuntimeException e) {
            database.rollback();
            throw e;
        } finally {
            database.setAutoCommit(true);
        }
    }

    List<Letter> waitingLetters() throws SQLException {
        List<Letter> letters = new ArrayList<>();
        try (Statement sql = database.createStatement();
                ResultSet rows = sql.executeQuery("select number, text from outbox where not sent order by number")) {
            while (rows.next()) {
                letters.add(new Letter(rows.getLong(1), rows.getString(2)));
            }
        }
        return letters;
    }

    void tick(Letter letter) throws SQLException {
        try (PreparedStatement sql = database.prepareStatement("update outbox set sent = true where number = ?")) {
            sql.setLong(1, letter.number());
            sql.executeUpdate();
        }
    }

    /** Old letters are of no use any more. */
    int tidyUp() throws SQLException {
        try (Statement sql = database.createStatement()) {
            return sql.executeUpdate("delete from outbox where sent");
        }
    }

    int adoptions() throws SQLException {
        try (Statement sql = database.createStatement();
                ResultSet rows = sql.executeQuery("select count(*) from adoption")) {
            rows.next();
            return rows.getInt(1);
        }
    }

    private void insert(String statement, String value) throws SQLException {
        try (PreparedStatement sql = database.prepareStatement(statement)) {
            sql.setString(1, value);
            sql.executeUpdate();
        }
    }

    @Override
    public void close() throws SQLException {
        database.close();
    }
}
