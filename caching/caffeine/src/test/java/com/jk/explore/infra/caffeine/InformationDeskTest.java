package com.jk.explore.infra.caffeine;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Duration;
import java.util.concurrent.atomic.AtomicLong;
import org.junit.jupiter.api.Test;

class InformationDeskTest {

    private final AtomicLong now = new AtomicLong();
    private final ControlTower tower = new ControlTower();
    private final InformationDesk desk = new InformationDesk(tower, 3, Duration.ofMinutes(5), now::get);

    @Test
    void asksTheTowerOnlyOnce() {
        tower.assign("A", "1");
        desk.gate("A");
        desk.gate("A");
        assertEquals(1, tower.calls());
    }

    @Test
    void aChangedGateIsSeenAtOnce() {
        tower.assign("A", "1");
        desk.gate("A");
        desk.gateChanged("A", "2");
        assertEquals("2", desk.gate("A"));
    }

    @Test
    void anAnswerIsDroppedWhenItsTimeIsUp() {
        tower.assign("A", "1");
        desk.gate("A");
        now.addAndGet(Duration.ofMinutes(5).toNanos());
        desk.gate("A");
        assertEquals(2, tower.calls());
    }

    @Test
    void neverKeepsMoreThanTheLimit() {
        for (int i = 0; i < 50; i++) {
            tower.assign("F" + i, "1");
            desk.gate("F" + i);
        }
        assertTrue(desk.answersOnCard() <= 3);
    }
}
