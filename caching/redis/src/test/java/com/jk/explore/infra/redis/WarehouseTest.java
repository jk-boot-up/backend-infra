package com.jk.explore.infra.redis;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class WarehouseTest {

    @Test
    void everyQuestionIsOneTrip() {
        Warehouse database = new Warehouse().stock("kettle", "25");
        assertEquals("25", database.price("kettle"));
        assertEquals("20", database.stock("kettle", "20").price("kettle"));
        assertEquals(2, database.trips());
    }
}
