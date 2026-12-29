package com.jk.explore.infra.graphql;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import graphql.ExecutionResult;
import java.util.Collections;
import java.util.Map;
import org.junit.jupiter.api.Test;

class ParkGuideTest {

    private final ParkOffice office = new ParkOffice();

    @Test
    void anUnknownTrailIsNullAndNotAnError() throws Exception {
        ExecutionResult result = new ParkGuide(office, false).ask("{ trail(name: \"Nowhere\") { name } }");
        assertEquals(Collections.singletonMap("trail", null), result.<Map<String, Object>>getData());
        assertTrue(result.getErrors().isEmpty());
    }

    @Test
    void bothWaysToFetchRangersGiveTheSameAnswer() throws Exception {
        String question = "{ trails { name ranger { name phone } } }";
        Object oneByOne = new ParkGuide(office, false).ask(question).getData();
        Object together = new ParkGuide(office, true).ask(question).getData();
        assertEquals(oneByOne, together);
    }

    @Test
    void aWrongQuestionIsRefusedBeforeAnythingIsFetched() throws Exception {
        ExecutionResult result = new ParkGuide(office, false).ask("{ trails { ranger { salary } } }");
        assertNull(result.getData());
        assertFalse(result.getErrors().isEmpty());
        assertEquals(0, office.cabinetOpened());
    }
}
