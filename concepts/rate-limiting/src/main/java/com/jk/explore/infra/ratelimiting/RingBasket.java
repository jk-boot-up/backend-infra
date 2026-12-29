package com.jk.explore.infra.ratelimiting;

/** Token bucket: a basket of swim rings. One comes back every few seconds, and nobody slides without a ring. */
final class RingBasket implements Guard {

    private final int size;
    private final long refillEvery;
    private int rings;
    private long lastRefill;

    RingBasket(int size, long refillEvery) {
        this.size = size;
        this.refillEvery = refillEvery;
        this.rings = size;
    }

    @Override
    public boolean mayPass(long now) {
        refill(now);
        if (rings == 0) {
            return false;
        }
        rings--;
        return true;
    }

    /** How long until the next ring. This is what a good server tells a caller it turns away. */
    long waitFor(long now) {
        refill(now);
        return rings > 0 ? 0 : lastRefill + refillEvery - now;
    }

    private void refill(long now) {
        long back = (now - lastRefill) / refillEvery;
        rings = (int) Math.min(size, rings + back);
        lastRefill += back * refillEvery;
    }
}
