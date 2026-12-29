package com.jk.explore.infra.liquibase;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import liquibase.Scope;
import liquibase.command.CommandScope;
import liquibase.exception.LiquibaseException;
import liquibase.ui.LoggerUIService;

/** One branch of the museum with its own database, and the Liquibase commands it needs. */
final class Museum implements AutoCloseable {

    private static final String CHANGES = "museum.xml";

    private final String url;
    private final Connection keepsItAlive;

    Museum(String name) throws SQLException {
        url = "jdbc:h2:mem:" + name;
        keepsItAlive = DriverManager.getConnection(url);
    }

    /** Carries out every change that is still missing here. The context says what kind of database this is. */
    void update(String context) throws LiquibaseException {
        execute(command("update", url).addArgumentValue("contexts", context));
    }

    /** Carries out only the first few of the missing changes. */
    void updateOnly(int changes) throws LiquibaseException {
        execute(command("updateCount", url).addArgumentValue("contexts", "real").addArgumentValue("count", changes));
    }

    /** Shows the SQL and changes nothing. */
    String preview(String context) throws LiquibaseException {
        ByteArrayOutputStream paper = new ByteArrayOutputStream();
        execute(command("updateSql", url).addArgumentValue("contexts", context).setOutput(paper));
        return paper.toString(StandardCharsets.UTF_8);
    }

    void goBack(int steps) throws LiquibaseException {
        execute(command("rollbackCount", url).addArgumentValue("count", steps));
    }

    /** The SQL for another kind of database, without having one. A small file stands in for its book of changes. */
    static String sqlFor(String product) throws LiquibaseException, IOException {
        Path folder = Files.createTempDirectory("museum");
        Path book = folder.resolve("book.csv");
        try {
            ByteArrayOutputStream paper = new ByteArrayOutputStream();
            execute(command("updateSql", "offline:" + product + "?changeLogFile=" + book)
                    .addArgumentValue("contexts", "real").setOutput(paper));
            return paper.toString(StandardCharsets.UTF_8);
        } finally {
            Files.deleteIfExists(book);
            Files.delete(folder);
        }
    }

    /** Liquibase's own messages go to its log, so that only the story is printed. */
    private static void execute(CommandScope command) throws LiquibaseException {
        try {
            Scope.child(Map.of(Scope.Attr.ui.name(), new LoggerUIService()), () -> {
                command.execute();
            });
        } catch (LiquibaseException e) {
            throw e;
        } catch (Exception e) {
            throw new LiquibaseException(e);
        }
    }

    private static CommandScope command(String name, String url) throws LiquibaseException {
        return new CommandScope(name).addArgumentValue("url", url).addArgumentValue("changelogFile", CHANGES)
                .setOutput(OutputStream.nullOutputStream());
    }

    void byHand(String sql) throws SQLException {
        try (Statement statement = keepsItAlive.createStatement()) {
            statement.execute(sql);
        }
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

    List<String> columns() throws SQLException {
        return list("select lower(column_name) from information_schema.columns where table_name = 'TRAIN' order by ordinal_position");
    }

    @Override
    public void close() throws SQLException {
        keepsItAlive.close();
    }
}
