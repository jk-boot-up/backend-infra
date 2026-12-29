package com.jk.explore.infra.hikaricp;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import com.zaxxer.hikari.HikariPoolMXBean;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.SQLTransientConnectionException;
import java.sql.Statement;
import java.util.Optional;

/** The pool: a few boats that are always ready, and that come back after every trip. */
final class Boathouse implements AutoCloseable {

    private final HikariDataSource pool;

    Boathouse(Lake lake, int boats, int patienceInMilliseconds) {
        HikariConfig config = new HikariConfig();
        config.setDataSource(lake);
        config.setPoolName("boathouse");
        config.setMaximumPoolSize(boats);
        config.setMinimumIdle(boats);
        config.setConnectionTimeout(patienceInMilliseconds);
        pool = new HikariDataSource(config);
    }

    /** Takes a boat, does something short, and brings it back. The try block makes sure of that, even after a mistake. */
    void trip() throws SQLException {
        try (Connection boat = pool.getConnection(); Statement statement = boat.createStatement()) {
            statement.execute("select 1");
        }
    }

    /** Takes a boat and leaves the bringing back to whoever asked. Empty if none came back in time. */
    Optional<Connection> take() throws SQLException {
        try {
            return Optional.of(pool.getConnection());
        } catch (SQLTransientConnectionException noneFree) {
            return Optional.empty();
        }
    }

    HikariPoolMXBean board() {
        return pool.getHikariPoolMXBean();
    }

    @Override
    public void close() {
        pool.close();
    }
}
