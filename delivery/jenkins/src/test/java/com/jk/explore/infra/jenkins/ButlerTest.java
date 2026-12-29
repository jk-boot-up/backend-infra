package com.jk.explore.infra.jenkins;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;
import org.junit.jupiter.api.Test;

class ButlerTest {

    private static final String LOG = "[Pipeline] echo\nNEWS: printed\n+ echo NEWS: not this one\nFinished: SUCCESS\n";

    @Test
    void onlyRealNewsCounts() {
        assertEquals(List.of("printed"), Butler.news(LOG));
    }

    @Test
    void theResultIsAtTheEnd() {
        assertEquals("SUCCESS", Butler.result(LOG));
        assertEquals("not yet", Butler.result("still running"));
    }
}
