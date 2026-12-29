package com.jk.explore.infra.opentofu;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class TofuTest {

    @Test
    void readsTheOneLineThatMatters() {
        assertEquals("add 4, change 0, take away 1", Tofu.read("...\nPlan: 4 to add, 0 to change, 1 to destroy.\n"));
    }

    @Test
    void noPlanLineMeansNothingToDo() {
        assertEquals("nothing to do", Tofu.read("No changes. Your infrastructure matches the configuration."));
    }
}
