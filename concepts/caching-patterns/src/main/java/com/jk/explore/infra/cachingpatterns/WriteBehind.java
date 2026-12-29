package com.jk.explore.infra.cachingpatterns;

import java.util.LinkedHashMap;
import java.util.Map;

/** Write-behind: the shelf now, the storeroom later in one walk. Fast, and what is still in the pocket can be lost. */
final class WriteBehind {

    private final Shelf shelf;
    private final Storeroom storeroom;
    private final Map<String, Integer> pocket = new LinkedHashMap<>();

    WriteBehind(Shelf shelf, Storeroom storeroom) {
        this.shelf = shelf;
        this.storeroom = storeroom;
    }

    void setPrice(String toy, int price) {
        shelf.put(toy, price);
        pocket.put(toy, price);
    }

    /** Only the newest price of each toy has to be carried. */
    void carryToTheStoreroom() {
        pocket.forEach(storeroom::setPrice);
        pocket.clear();
    }

    /** The power fails: shelf and pocket are both only memory. */
    int powerCut() {
        int lost = pocket.size();
        pocket.keySet().forEach(shelf::remove);
        pocket.clear();
        return lost;
    }
}
