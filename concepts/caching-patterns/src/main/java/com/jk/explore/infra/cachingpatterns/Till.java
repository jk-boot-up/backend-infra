package com.jk.explore.infra.cachingpatterns;

import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;

/** Cache-aside: the till looks at the shelf, and walks to the storeroom itself when there is no tag. */
final class Till {

    private final Shelf shelf;
    private final Storeroom storeroom;
    private final Map<String, CompletableFuture<Integer>> onTheWay = new ConcurrentHashMap<>();

    Till(Shelf shelf, Storeroom storeroom) {
        this.shelf = shelf;
        this.storeroom = storeroom;
    }

    Integer price(String toy) {
        Integer tag = shelf.read(toy);
        if (tag != null) {
            return tag;
        }
        Integer price = storeroom.price(toy);
        if (price != null) {
            shelf.put(toy, price);
        }
        return price;
    }

    /** Also remembers that a toy does not exist, for a short time. */
    Integer priceOrRemembered(String toy) {
        Integer tag = shelf.read(toy);
        if (tag != null) {
            return tag == Shelf.NO_SUCH_TOY ? null : tag;
        }
        Integer price = storeroom.price(toy);
        shelf.put(toy, price == null ? Shelf.NO_SUCH_TOY : price, 5);
        return price;
    }

    /** One helper walks, and everybody else with the same question waits for that helper. */
    Integer priceOneWalk(String toy) {
        Integer tag = shelf.read(toy);
        if (tag != null) {
            return tag;
        }
        CompletableFuture<Integer> mine = new CompletableFuture<>();
        CompletableFuture<Integer> walking = onTheWay.putIfAbsent(toy, mine);
        if (walking != null) {
            return walking.join();
        }
        try {
            Integer again = shelf.read(toy);
            Integer price = again != null ? again : storeroom.price(toy);
            if (price != null) {
                shelf.put(toy, price);
            }
            mine.complete(price);
            return price;
        } catch (RuntimeException e) {
            mine.completeExceptionally(e);
            throw e;
        } finally {
            onTheWay.remove(toy);
        }
    }
}
