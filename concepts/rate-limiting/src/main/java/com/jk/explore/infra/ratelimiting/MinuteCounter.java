package com.jk.explore.infra.ratelimiting;

/** Fixed window: counts, and starts again from zero at every full minute. */
final class MinuteCounter implements Guard {

    private final int limit;
    private final long window;
    private long currentWindow = -1;
    private int count;

    MinuteCounter(int limit, long window) {
        this.limit = limit;
        this.window = window;
    }

    @Override
    public boolean mayPass(long now) {
        if (now / window != currentWindow) {
            currentWindow = now / window;
            count = 0;
        }
        if (count == limit) {
            return false;
        }
        count++;
        return true;
    }
}
