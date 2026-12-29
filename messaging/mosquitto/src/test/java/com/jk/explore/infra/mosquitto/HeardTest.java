package com.jk.explore.infra.mosquitto;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class HeardTest {

    @Test
    void aMessageIsPrintedWithItsTopic() {
        assertEquals("vineyard/north = 4", new Radio.Heard("vineyard/north", "4", false).toString());
    }
}
