package com.jk.explore.infra.liquibase;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.junit.jupiter.api.Test;

class MuseumTest {

    @Test
    void aPreviewChangesNothing() throws Exception {
        try (Museum museum = new Museum("t1")) {
            museum.preview("real");
            assertTrue(museum.columns().isEmpty());
        }
    }

    @Test
    void goingBackAndForwardEndsAtTheSamePlace() throws Exception {
        try (Museum museum = new Museum("t2")) {
            museum.update("real");
            List<String> before = museum.columns();
            museum.goBack(2);
            museum.update("real");
            assertEquals(before, museum.columns());
        }
    }

    @Test
    void practiceTrainsNeverReachTheRealMuseum() throws Exception {
        try (Museum museum = new Museum("t3")) {
            museum.update("real");
            assertEquals(List.of("Green Arrow"), museum.list("select name from train"));
        }
    }
}
