package com.jk.explore.infra.flyway;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import org.flywaydb.core.Flyway;

/** One computer with its own database. */
final class Database implements AutoCloseable {

    private final String url;
    private final Connection keepsItAlive;

    Database(String name) throws SQLException {
        url = "jdbc:h2:mem:" + name;
        keepsItAlive = DriverManager.getConnection(url, "sa", "");
    }

    /** Flyway for this database, reading its change notes from these folders. */
    Flyway notesFrom(String... folders) {
        String[] places = List.of(folders).stream().map(folder -> "classpath:" + folder).toArray(String[]::new);
        return Flyway.configure().dataSource(url, "sa", "").locations(places).load();
    }

    void byHand(String sql) throws SQLException {
        try (Statement statement = keepsItAlive.createStatement()) {
            statement.execute(sql);
        }
    }

    List<String> columns() throws SQLException {
        return list("select lower(column_name) from information_schema.columns where table_name = 'MEMBER' order by ordinal_position");
    }

    List<String> list(String sql) throws SQLException {
        List<String> found = new ArrayList<>();
        try (Statement statement = keepsItAlive.createStatement(); ResultSet rows = statement.executeQuery(sql)) {
            while (rows.next()) {
                found.add(rows.getString(1));
            }
        }
        return found;
    }

    @Override
    public void close() throws SQLException {
        keepsItAlive.close();
    }
}
