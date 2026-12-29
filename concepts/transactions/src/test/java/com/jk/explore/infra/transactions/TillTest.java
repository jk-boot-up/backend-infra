package com.jk.explore.infra.transactions;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.sql.Connection;
import java.sql.SQLException;
import org.junit.jupiter.api.Test;

class TillTest {

    private static Till till(String shop) throws SQLException {
        return new Till(shop, Connection.TRANSACTION_READ_COMMITTED);
    }

    @Test
    void whatWasNotSavedIsGone() throws SQLException {
        Till.open("t1");
        try (Till till = till("t1")) {
            till.change("update shelf set pieces = 1 where thing = 'honey'");
        }
        try (Till till = till("t1")) {
            assertEquals(5, till.honey());
        }
    }

    @Test
    void theShelfNeverGoesBelowZero() throws SQLException {
        Till.open("t2");
        try (Till till = till("t2")) {
            assertThrows(SQLException.class, () -> till.change("update shelf set pieces = -1 where thing = 'honey'"));
        }
    }

    @Test
    void askingForTheRightVersionStopsTheSlowerSeller() throws SQLException {
        Till.open("t3");
        try (Till till = till("t3")) {
            assertEquals(1, till.change("update shelf set version = 2 where thing = 'honey' and version = 1"));
            assertEquals(0, till.change("update shelf set version = 2 where thing = 'honey' and version = 1"));
        }
    }
}
