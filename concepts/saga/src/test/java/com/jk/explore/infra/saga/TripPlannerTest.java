package com.jk.explore.infra.saga;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.junit.jupiter.api.Test;

class TripPlannerTest {

    private final Booking bus = new Booking("bus", 10);
    private final Booking museum = new Booking("museum", 10);
    private final Booking lunch = new Booking("restaurant", 5);
    private final List<String> diary = TripPlanner.newDiary();

    @Test
    void whenTheLastStepFailsNothingStaysBooked() {
        assertFalse(new TripPlanner(List.of(bus, museum, lunch), 8, diary).plan(TripPlanner.NEVER));
        assertEquals(0, bus.taken() + museum.taken() + lunch.taken());
        assertTrue(diary.indexOf("cancelled museum") < diary.indexOf("cancelled bus"));
    }

    @Test
    void anotherPlannerContinuesWithoutBookingTwice() {
        List<Booking> steps = List.of(bus, museum, lunch);
        new TripPlanner(steps, 4, diary).plan(1);
        assertTrue(new TripPlanner(steps, 4, diary).carryOn());
        assertEquals(List.of(4, 4, 4), steps.stream().map(Booking::taken).toList());
    }

    @Test
    void aCancellationIsRepeatedUntilItWorks() {
        bus.phoneIsBusy(3);
        new TripPlanner(List.of(bus, lunch), 8, diary).plan(TripPlanner.NEVER);
        assertEquals(0, bus.taken());
    }
}
