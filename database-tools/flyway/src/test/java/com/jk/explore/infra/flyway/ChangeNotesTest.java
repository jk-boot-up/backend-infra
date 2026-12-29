package com.jk.explore.infra.flyway;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.List;
import org.flywaydb.core.Flyway;
import org.flywaydb.core.api.FlywayException;
import org.junit.jupiter.api.Test;

class ChangeNotesTest {

    @Test
    void notesAreCarriedOutInOrder() throws Exception {
        try (Database database = new Database("t1")) {
            Flyway flyway = database.notesFrom("notes", "later");
            flyway.migrate();
            assertEquals(List.of("1", "2", "3", "4", "5"), SwimmingClub.versions(flyway));
        }
    }

    @Test
    void aFailedNoteBlocksEverythingUntilItIsRepaired() throws Exception {
        try (Database database = new Database("t2")) {
            assertThrows(FlywayException.class, () -> database.notesFrom("notes", "mistake").migrate());
            assertThrows(FlywayException.class, () -> database.notesFrom("notes", "repaired").migrate());
            database.notesFrom("notes", "repaired").repair();
            assertEquals(1, database.notesFrom("notes", "repaired").migrate().migrationsExecuted);
        }
    }

    @Test
    void splittingTheNameLosesNobody() throws Exception {
        try (Database database = new Database("t3")) {
            database.notesFrom("notes", "later").migrate();
            assertEquals(List.of("Ida Berg", "Paul Lind"),
                    database.list("select first_name || ' ' || last_name from member order by id"));
        }
    }
}
