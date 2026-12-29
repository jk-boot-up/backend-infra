package com.jk.explore.infra.sharding;

import java.util.HashMap;
import java.util.Map;

/** One server: it keeps the parcels of some families, and only has room for a limited number of families. */
final class PostOffice {

    private final int room;
    private final Map<String, Integer> parcels = new HashMap<>();
    private int visits;

    PostOffice(int room) {
        this.room = room;
    }

    /** Returns false when a new family no longer fits. */
    boolean store(String family, int count) {
        visits += count;
        if (!parcels.containsKey(family) && parcels.size() == room) {
            return false;
        }
        parcels.merge(family, count, Integer::sum);
        return true;
    }

    int parcelsOf(String family) {
        return parcels.getOrDefault(family, 0);
    }

    int families() {
        return parcels.size();
    }

    int allParcels() {
        return parcels.values().stream().mapToInt(Integer::intValue).sum();
    }

    /** How often somebody stood at this counter. */
    int visits() {
        return visits;
    }
}
