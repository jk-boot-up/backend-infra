package com.jk.explore.infra.hikaricp;

import java.io.PrintWriter;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.logging.Logger;
import javax.sql.DataSource;

/** The way to the database without a pool: every trip gets a new connection. It counts how many were made. */
final class Lake implements DataSource {

    private final String address;
    private final AtomicInteger built = new AtomicInteger();

    Lake(String name) {
        address = "jdbc:h2:mem:" + name + ";DB_CLOSE_DELAY=-1";
    }

    int built() {
        return built.get();
    }

    @Override
    public Connection getConnection() throws SQLException {
        built.incrementAndGet();
        return DriverManager.getConnection(address);
    }

    @Override
    public Connection getConnection(String user, String password) throws SQLException {
        return getConnection();
    }

    @Override
    public PrintWriter getLogWriter() {
        return null;
    }

    @Override
    public void setLogWriter(PrintWriter out) {
        // Nothing is logged here.
    }

    @Override
    public void setLoginTimeout(int seconds) {
        // A database inside the program answers at once.
    }

    @Override
    public int getLoginTimeout() {
        return 0;
    }

    @Override
    public Logger getParentLogger() {
        return Logger.getGlobal();
    }

    @Override
    public <T> T unwrap(Class<T> type) throws SQLException {
        throw new SQLException("there is nothing inside");
    }

    @Override
    public boolean isWrapperFor(Class<?> type) {
        return false;
    }
}
