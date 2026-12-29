package com.jk.explore.infra.liquibase;

import java.io.PrintStream;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import liquibase.exception.LiquibaseException;

/** A railway museum with several branches. One list of changes keeps all their databases alike. */
public final class RailwayMuseum {

    private static final Logger QUIET = Logger.getLogger("liquibase");

    private RailwayMuseum() {
    }

    public static void main(String[] args) throws Exception {
        // Liquibase prints "Waiting for changelog lock" straight to the console. It goes to the error channel instead.
        PrintStream console = System.out;
        System.setOut(System.err);
        console.print(run());
    }

    public static String run() throws Exception {
        QUIET.setLevel(Level.OFF);
        System.setProperty("liquibase.changelogLockPollRate", "1");
        Story story = new Story();

        story.moment("LOOK BEFORE YOU LEAP");
        try (Museum main = new Museum("main")) {
            String preview = main.preview("real");
            story.say("the plan shows how the table would be made: " + preview.toLowerCase().contains("create table"));
            story.say("columns in the train table now: " + main.columns().size());

            story.moment("ONE LIST OF CHANGES");
            main.update("real");
            main.list("select id || ' (by ' || author || ')' from databasechangelog order by orderexecuted")
                    .forEach(story::say);
            story.say("the train table: " + main.columns());
            main.update("real");
            story.say("the same list again, changes in the book: "
                    + main.list("select count(*) from databasechangelog").getFirst());

            story.moment("GO BACK");
            main.goBack(1);
            story.say("one step back, trains: " + main.list("select name from train"));
            main.goBack(1);
            story.say("two steps back, the train table: " + main.columns());
            main.update("real");
            story.say("and forward again, trains: " + main.list("select name from train"));
        }

        story.moment("ONE LIST, MANY DATABASES");
        for (String product : List.of("h2", "postgresql", "mysql")) {
            story.say(product + ": " + idColumn(Museum.sqlFor(product)));
        }

        story.moment("ONLY FOR PRACTICE");
        try (Museum school = new Museum("school")) {
            school.update("practice");
            story.say("the training room has: " + school.list("select name from train order by id"));
        }

        story.moment("SOMEBODY WAS HERE BEFORE");
        try (Museum old = new Museum("old")) {
            old.byHand("create table visitor (name varchar(100))");
            old.byHand("insert into visitor values ('Emil')");
            old.update("real");
            story.say("the visitor table was already there: "
                    + old.list("select lower(exectype) from databasechangelog where id = 'visitors'").getFirst()
                    + ", nothing broken");
            story.say("visitors still in it: " + old.list("select name from visitor"));
        }

        story.moment("TWO AT THE SAME TIME");
        try (Museum shared = new Museum("shared"); ExecutorService programs = Executors.newFixedThreadPool(2)) {
            shared.updateOnly(1);
            Callable<String> start = () -> {
                shared.update("real");
                return "fine";
            };
            List<Future<String>> both = List.of(programs.submit(start), programs.submit(start));
            story.say("two programs start in the same moment: " + both.get(0).get() + ", " + both.get(1).get());
            story.say("Green Arrow is in the table " + shared.list("select count(*) from train").getFirst() + " time");
        }
        return story.text();
    }

    /** How each database writes "a number that counts up by itself". */
    static String idColumn(String sql) throws LiquibaseException {
        Matcher found = Pattern.compile("CREATE TABLE \\S*train\\S* \\((.*?), \\S*name\\S* ", Pattern.CASE_INSENSITIVE).matcher(sql);
        if (!found.find()) {
            throw new LiquibaseException("no train table in: " + sql);
        }
        return found.group(1);
    }
}
