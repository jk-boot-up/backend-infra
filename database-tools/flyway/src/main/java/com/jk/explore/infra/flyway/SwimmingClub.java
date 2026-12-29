package com.jk.explore.infra.flyway;

import java.util.Arrays;
import java.util.List;
import org.flywaydb.core.Flyway;
import org.flywaydb.core.api.FlywayException;
import org.flywaydb.core.api.MigrationInfo;

/** A swimming club keeps its members in a table, on more than one computer, and the table keeps changing. */
public final class SwimmingClub {

    private SwimmingClub() {
    }

    public static void main(String[] args) throws Exception {
        System.out.print(run());
    }

    public static String run() throws Exception {
        Story story = new Story();

        story.moment("CHANGED BY HAND");
        try (Database office = new Database("office"); Database pool = new Database("pool")) {
            office.byHand("create table member (id int primary key, name varchar(100))");
            pool.byHand("create table member (id int primary key, name varchar(100))");
            office.byHand("alter table member add column phone varchar(30)");
            story.say("the office computer: " + office.columns());
            story.say("the pool computer:   " + pool.columns() + "  <- SOMEBODY FORGOT");
        }

        try (Database office = new Database("office2"); Database pool = new Database("pool2")) {
            story.moment("CHANGE NOTES");
            Flyway notes = office.notesFrom("notes");
            story.say("notes carried out: " + notes.migrate().migrationsExecuted);
            for (MigrationInfo note : notes.info().applied()) {
                story.say("  " + note.getVersion() + " " + note.getDescription());
            }
            story.say("the office computer: " + office.columns());

            story.moment("A NEW COMPUTER");
            story.say("an empty database reads the same notes: " + pool.notesFrom("notes").migrate().migrationsExecuted);
            story.say("both tables are the same: " + office.columns().equals(pool.columns()));

            story.moment("NOTHING TO DO");
            story.say("start the program again, notes carried out: " + notes.migrate().migrationsExecuted);

            story.moment("SOMEBODY REWRITES A NOTE");
            try {
                office.notesFrom("rewritten").migrate();
            } catch (FlywayException e) {
                story.say("note 2 was changed after it was carried out: refused");
                story.say("the reason has to do with: " + (e.getMessage().contains("checksum") ? "its checksum" : e.getMessage()));
            }

            story.moment("A NOTE WITH A MISTAKE");
            try {
                pool.notesFrom("notes", "mistake").migrate();
            } catch (FlywayException e) {
                story.say("note 4 says \"membr\" instead of \"member\": stopped");
            }
            Flyway repaired = pool.notesFrom("notes", "repaired");
            repaired.repair();
            story.say("correct the note, tidy up, try again: " + repaired.migrate().migrationsExecuted);
            story.say("the pool computer: " + pool.columns());

            story.moment("WITHOUT CLOSING THE CLUB");
            Flyway onlyAdd = Flyway.configure().configuration(office.notesFrom("notes", "later").getConfiguration()).target("4").load();
            onlyAdd.migrate();
            story.say("first only add: " + office.columns());
            story.say("the old program still finds: " + office.list("select name from member order by id"));
            story.say("the new program finds:      " + office.list("select last_name from member order by id"));
            office.notesFrom("notes", "later").migrate();
            story.say("days later, take the old one away: " + office.columns());
        }

        story.moment("A TABLE WITHOUT NOTES");
        try (Database old = new Database("old")) {
            old.byHand("create table member (id int primary key, name varchar(100) not null)");
            old.byHand("insert into member values (7, 'Rosa Falk')");
            try {
                old.notesFrom("notes").migrate();
            } catch (FlywayException e) {
                story.say("a table is already here, but no notes: Flyway does not dare");
            }
            Flyway from1 = Flyway.configure().configuration(old.notesFrom("notes").getConfiguration()).baselineVersion("1").load();
            from1.baseline();
            story.say("tell it \"this is how it looks after note 1\", then carry on: " + from1.migrate().migrationsExecuted);
            List<String> names = old.list("select name from member order by id");
            story.say("members: " + names);
        }
        return story.text();
    }

    /** The versions that were carried out, for the tests. */
    static List<String> versions(Flyway flyway) {
        return Arrays.stream(flyway.info().applied()).map(note -> String.valueOf(note.getVersion())).toList();
    }
}
