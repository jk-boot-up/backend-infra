package com.jk.explore.infra.quartz;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Properties;
import org.quartz.Scheduler;
import org.quartz.SchedulerException;
import org.quartz.impl.SchedulerRepository;
import org.quartz.impl.StdSchedulerFactory;

/** Makes schedulers: one that only remembers in its head, and one that writes everything in a book (a database). */
final class Towers {

    private static final String BOOK = "jdbc:h2:mem:book;DB_CLOSE_DELAY=-1";

    private Towers() {
    }

    static Scheduler inTheHead(String name) throws SchedulerException {
        return start(settings(name, name));
    }

    /** Several bell-ringers with the same tower name and the same book work as one. */
    static Scheduler withBook(String tower, String ringer) throws SchedulerException {
        Properties settings = settings(tower, ringer);
        settings.setProperty("org.quartz.jobStore.class", "org.quartz.impl.jdbcjobstore.JobStoreTX");
        settings.setProperty("org.quartz.jobStore.driverDelegateClass", "org.quartz.impl.jdbcjobstore.StdJDBCDelegate");
        String source = "book-of-" + ringer;
        settings.setProperty("org.quartz.jobStore.dataSource", source);
        settings.setProperty("org.quartz.jobStore.isClustered", "true");
        settings.setProperty("org.quartz.dataSource." + source + ".provider", "hikaricp");
        settings.setProperty("org.quartz.dataSource." + source + ".driver", "org.h2.Driver");
        settings.setProperty("org.quartz.dataSource." + source + ".URL", BOOK);
        settings.setProperty("org.quartz.dataSource." + source + ".user", "sa");
        settings.setProperty("org.quartz.dataSource." + source + ".password", "");
        settings.setProperty("org.quartz.dataSource." + source + ".maxConnections", "4");
        Scheduler scheduler = start(settings);
        // Quartz keeps one scheduler for each name in a program. The two ringers of the story would normally be two
        // programs on two computers, so this one is taken off that list.
        SchedulerRepository.getInstance().remove(tower);
        return scheduler;
    }

    private static Properties settings(String name, String id) {
        Properties settings = new Properties();
        settings.setProperty("org.quartz.scheduler.instanceName", name);
        settings.setProperty("org.quartz.scheduler.instanceId", id);
        settings.setProperty("org.quartz.scheduler.makeSchedulerThreadDaemon", "true");
        settings.setProperty("org.quartz.threadPool.class", "org.quartz.simpl.SimpleThreadPool");
        settings.setProperty("org.quartz.threadPool.threadCount", "4");
        settings.setProperty("org.quartz.threadPool.makeThreadsDaemons", "true");
        return settings;
    }

    private static Scheduler start(Properties settings) throws SchedulerException {
        return new StdSchedulerFactory(settings).getScheduler();
    }

    /** The tables come with Quartz. */
    static void prepareBook() throws SQLException, IOException {
        try (InputStream file = Scheduler.class.getResourceAsStream("/org/quartz/impl/jdbcjobstore/tables_h2.sql");
                Connection database = DriverManager.getConnection(BOOK, "sa", "");
                Statement sql = database.createStatement()) {
            sql.execute("drop all objects");
            sql.execute(new String(file.readAllBytes(), StandardCharsets.UTF_8));
        }
    }
}
