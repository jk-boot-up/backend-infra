package com.jk.explore.infra.transactions;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.SQLTimeoutException;
import java.sql.Statement;

/** One seller at one till: a connection to the shop's database that never saves by itself. */
final class Till implements AutoCloseable {

    private final Connection connection;

    /** The level says how much this seller may notice of the others' work. */
    Till(String shop, int level) throws SQLException {
        connection = DriverManager.getConnection("jdbc:h2:mem:" + shop + ";DB_CLOSE_DELAY=-1;LOCK_TIMEOUT=300");
        connection.setTransactionIsolation(level);
        connection.setAutoCommit(false);
    }

    static void open(String shop) throws SQLException {
        try (Till first = new Till(shop, Connection.TRANSACTION_READ_COMMITTED); Statement sql = first.connection.createStatement()) {
            sql.execute("create table shelf (thing varchar primary key, pieces int not null check (pieces >= 0), version int not null)");
            sql.execute("create table cash (box int primary key, euros int not null)");
            sql.execute("create table dog (name varchar primary key, awake boolean not null)");
            sql.execute("insert into shelf values ('honey', 5, 1), ('candles', 5, 1)");
            sql.execute("insert into cash values (1, 100)");
            sql.execute("insert into dog values ('Bello', true), ('Luna', true)");
            first.commit();
        }
    }

    /** Runs a change and says how many rows it touched. */
    int change(String sql, Object... values) throws SQLException {
        try (PreparedStatement statement = prepare(sql, values)) {
            return statement.executeUpdate();
        }
    }

    /** Asks for one number. */
    int ask(String sql, Object... values) throws SQLException {
        try (PreparedStatement statement = prepare(sql, values); ResultSet rows = statement.executeQuery()) {
            rows.next();
            return rows.getInt(1);
        }
    }

    /** Reads rows and holds on to them: until this seller is finished, nobody else can hold or change them. */
    void hold(String sql) throws SQLException {
        try (PreparedStatement statement = prepare(sql); ResultSet rows = statement.executeQuery()) {
            while (rows.next()) {
                rows.getString(1);
            }
        }
    }

    /** Tries to hold the rows, and gives up after a short time. */
    boolean canHold(String sql) throws SQLException {
        try {
            hold(sql);
            return true;
        } catch (SQLTimeoutException somebodyElseHasThem) {
            rollback();
            return false;
        }
    }

    int honey() throws SQLException {
        return ask("select pieces from shelf where thing = 'honey'");
    }

    private PreparedStatement prepare(String sql, Object... values) throws SQLException {
        PreparedStatement statement = connection.prepareStatement(sql);
        for (int i = 0; i < values.length; i++) {
            statement.setObject(i + 1, values[i]);
        }
        return statement;
    }

    void commit() throws SQLException {
        connection.commit();
    }

    void rollback() throws SQLException {
        connection.rollback();
    }

    @Override
    public void close() throws SQLException {
        connection.rollback();
        connection.close();
    }
}
