package com.jk.explore.infra.cachingpatterns;

/** Write-through: storeroom and shelf are changed together. Safe, and every change costs a walk. */
final class WriteThrough {

    private final Shelf shelf;
    private final Storeroom storeroom;

    WriteThrough(Shelf shelf, Storeroom storeroom) {
        this.shelf = shelf;
        this.storeroom = storeroom;
    }

    void setPrice(String toy, int price) {
        storeroom.setPrice(toy, price);
        shelf.put(toy, price);
    }
}
