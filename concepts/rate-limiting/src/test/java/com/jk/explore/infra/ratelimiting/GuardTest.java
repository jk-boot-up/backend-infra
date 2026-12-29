package com.jk.explore.infra.ratelimiting;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class GuardTest {

    @Test
    void theCounterStartsAgainInTheNextWindow() {
        Guard guard = new MinuteCounter(2, 100);
        assertEquals(2, WaterSlide.passed(guard, 5, 0));
        assertEquals(2, WaterSlide.passed(guard, 5, 100));
    }

    @Test
    void theListNeverAllowsMoreThanTheLimitInAnyWindow() {
        LastMinuteList guard = new LastMinuteList(3, 100);
        assertEquals(3, WaterSlide.passed(guard, 5, 90));
        assertEquals(0, WaterSlide.passed(guard, 5, 189));
        assertEquals(3, WaterSlide.passed(guard, 5, 190));
    }

    @Test
    void theBasketRefillsSlowlyAndNeverOverflows() {
        RingBasket basket = new RingBasket(2, 10);
        assertEquals(2, WaterSlide.passed(basket, 5, 0));
        assertEquals(10, basket.waitFor(0));
        assertFalse(basket.mayPass(9));
        assertTrue(basket.mayPass(10));
        assertEquals(2, WaterSlide.passed(basket, 5, 10_000));
    }

    @Test
    void theStairsKeepASteadyPace() {
        WaitingStairs stairs = new WaitingStairs(1, 10);
        assertEquals(0, stairs.join(0));
        assertEquals(10, stairs.join(0));
        assertEquals(-1, stairs.join(0));
        assertEquals(20, stairs.join(15));
    }
}
