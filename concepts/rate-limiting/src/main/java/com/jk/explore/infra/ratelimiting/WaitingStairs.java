package com.jk.explore.infra.ratelimiting;

/** Leaky bucket: people wait on the stairs, and slide one by one at a steady pace. Full stairs turn people away. */
final class WaitingStairs {

    private final int steps;
    private final long pace;
    private long nextSlide;

    WaitingStairs(int steps, long pace) {
        this.steps = steps;
        this.pace = pace;
    }

    /** Returns when this person will slide, or -1 when the stairs are full. */
    long join(long now) {
        long slideAt = Math.max(now, nextSlide);
        if (slideAt - now > steps * pace) {
            return -1;
        }
        nextSlide = slideAt + pace;
        return slideAt;
    }
}
