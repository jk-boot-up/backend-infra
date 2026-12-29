package com.jk.explore.infra.hikaricp;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.sql.Connection;
import java.sql.SQLException;
import org.junit.jupiter.api.Test;

class BoathouseTest {

    @Test
    void aBoatComesBackEvenAfterAMistake() throws SQLException {
        try (Boathouse house = new Boathouse(new Lake("t1"), 1, 300)) {
            assertThrows(SQLException.class, () -> {
                try (Connection boat = house.take().orElseThrow()) {
                    boat.createStatement().execute("this is not sql");
                }
            });
            assertTrue(house.take().isPresent());
        }
    }

    @Test
    void whatWasNotSavedIsGoneForTheNextGuest() throws SQLException {
        try (Boathouse house = new Boathouse(new Lake("t2"), 1, 300)) {
            try (Connection boat = house.take().orElseThrow()) {
                boat.createStatement().execute("create table guest (name varchar)");
                boat.setAutoCommit(false);
                boat.createStatement().execute("insert into guest values ('Pia')");
            }
            try (Connection boat = house.take().orElseThrow(); var rows = boat.createStatement().executeQuery("select count(*) from guest")) {
                rows.next();
                assertEquals(0, rows.getInt(1));
            }
        }
    }

    @Test
    void tooManyBoatsMakeItSlower() {
        assertTrue(SaturdayRush.minutes(60, 4) < SaturdayRush.minutes(60, 2));
        assertTrue(SaturdayRush.minutes(60, 4) < SaturdayRush.minutes(60, 50));
    }
}
