package com.jk.explore.infra.cachingpatterns;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/** The cache: price tags on the shelf next to the till. Each tag may have a best-before time. */
final class Shelf {

    static final int NO_SUCH_TOY = -1;

    private record Tag(int price, long goodUntil) {
    }

    private final Map<String, Tag> tags = new ConcurrentHashMap<>();
    private long now;

    void put(String toy, int price) {
        tags.put(toy, new Tag(price, Long.MAX_VALUE));
    }

    void put(String toy, int price, long goodFor) {
        tags.put(toy, new Tag(price, now + goodFor));
    }

    /** Returns null when there is no tag, or when it is too old. */
    Integer read(String toy) {
        Tag tag = tags.get(toy);
        return tag == null || tag.goodUntil() <= now ? null : tag.price();
    }

    void remove(String toy) {
        tags.remove(toy);
    }

    void minutesPass(long minutes) {
        now += minutes;
    }
}
