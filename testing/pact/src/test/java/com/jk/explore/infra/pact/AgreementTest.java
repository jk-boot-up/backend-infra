package com.jk.explore.infra.pact;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class AgreementTest {

    @TempDir
    Path folder;

    @Test
    void aMissingFieldIsNamed() throws Exception {
        Agreement.practise(folder);
        try (Tailor tailor = new Tailor("{\"size\": 122}")) {
            List<String> problems = Agreement.problems(folder, tailor.port());
            assertTrue(problems.toString().contains("colour"), problems.toString());
        }
        try (Tailor tailor = new Tailor("{\"size\": 122, \"colour\": \"red\"}")) {
            assertEquals(List.of(), Agreement.problems(folder, tailor.port()));
        }
    }

    @Test
    void withoutAFileNothingIsCheckedByMistake() {
        assertThrows(IllegalStateException.class, () -> Agreement.problems(folder, 1));
    }
}
