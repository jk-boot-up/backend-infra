package com.jk.explore.infra.alertmanager;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;
import org.junit.jupiter.api.Test;

class TelephonesTest {

    @Test
    void aMessageIsReadAsOneCall() {
        String message = """
                {"receiver":"x","status":"resolved","alerts":[{"status":"resolved","labels":{"alertname":"PumpStopped",\
                "place":"cellar","pool":"sports","severity":"warning"}}]}""";
        assertEquals(new Telephones.Call("attendant", true, List.of("PumpStopped (cellar)")), Telephones.read("attendant", message));
    }
}
