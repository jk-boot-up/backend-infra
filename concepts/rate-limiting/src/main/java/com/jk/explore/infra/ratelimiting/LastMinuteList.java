package com.jk.explore.infra.ratelimiting;

import java.util.ArrayDeque;
import java.util.Deque;

/** Sliding window: writes down every slide, and looks back exactly one minute from now. */
final class LastMinuteList implements Guard {

    private final int limit;
    private final long window;
    private final Deque<Long> slides = new ArrayDeque<>();

    LastMinuteList(int limit, long window) {
        this.limit = limit;
        this.window = window;
    }

    @Override
    public boolean mayPass(long now) {
        while (!slides.isEmpty() && slides.peekFirst() <= now - window) {
            slides.removeFirst();
        }
        if (slides.size() == limit) {
            return false;
        }
        slides.addLast(now);
        return true;
    }

    int remembered() {
        return slides.size();
    }
}
