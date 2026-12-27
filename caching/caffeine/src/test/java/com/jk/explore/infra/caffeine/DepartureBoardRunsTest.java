package com.jk.explore.infra.caffeine;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;

/** The whole story must print exactly the golden output. Ports, ids and times are never printed. */
class DepartureBoardRunsTest {

    @Test
    void theStoryMatchesTheGoldenFile() throws Exception {
        assertEquals(Files.readString(Path.of("docs", "expected-output.txt")), DepartureBoard.run());
    }
}
