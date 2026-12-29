package com.jk.explore.infra.distributedlocks;

import java.util.Optional;

/** A hook with one key. Whoever holds the key may use the telescope, but only until the time on it has run out. */
final class KeyHook {

    static final int FOR_EVER = Integer.MAX_VALUE;

    private Key current;
    private int lastNumber;

    /** Gives the key away if it is free, or if the time of the last holder is over. */
    Optional<Key> take(String who, int now, int minutes) {
        if (current != null && now < current.until()) {
            return Optional.empty();
        }
        current = new Key(who, ++lastNumber, minutes == FOR_EVER ? FOR_EVER : now + minutes);
        return Optional.of(current);
    }

    /** Takes a key back, but only if it is the one that is out at the moment. */
    boolean giveBack(Key key) {
        if (current == null || current.number() != key.number()) {
            return false;
        }
        current = null;
        return true;
    }

    /** The careless way: the hook is simply free again, whoever asks for it. */
    void clear() {
        current = null;
    }

    /** Every key has a higher number than all keys before it. */
    record Key(String holder, int number, int until) {
    }
}
