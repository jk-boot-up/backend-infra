package com.jk.explore.infra.consistency;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Set;
import org.junit.jupiter.api.Test;

class BoardTest {

    private final Board one = new Board();
    private final Board two = new Board();

    @Test
    void theOrderOfMeetingDoesNotMatter() {
        one.write(new Notice("early", 1));
        two.write(new Notice("late", 2));
        two.meet(one);
        assertEquals("late", one.read().text());
        assertEquals("late", two.read().text());
    }

    @Test
    void noSingerIsEverLost() {
        one.join("Ana");
        two.join("Ben");
        one.meet(two);
        assertEquals(Set.of("Ana", "Ben"), one.singers());
        assertEquals(one.singers(), two.singers());
    }

    @Test
    void theCarefulWayChangesBothOrNone() {
        Road road = new Road(one, two);
        road.snowedIn();
        assertFalse(road.writeOnBoth(new Notice("new", 1)));
        assertEquals(one.read(), two.read());
    }

    @Test
    void writingAndAskingMustOverlap() {
        assertEquals(0, Majority.missed(5, 3, 3));
        assertEquals(0, Majority.missed(5, 4, 2));
        assertTrue(Majority.missed(5, 3, 2) > 0);
    }
}
