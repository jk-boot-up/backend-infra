package com.jk.explore.infra.memcached;

import java.util.concurrent.atomic.AtomicInteger;
import net.rubyeye.xmemcached.MemcachedClient;

/** Serves finished recipe pages: from Memcached when possible, built from the database when not. */
final class RecipePages {

    private final MemcachedClient cache;
    private final AtomicInteger built = new AtomicInteger();

    RecipePages(MemcachedClient cache) {
        this.cache = cache;
    }

    String page(String recipe) throws Exception {
        String page = cache.get("page:" + recipe);
        if (page == null) {
            page = build(recipe);
            cache.set("page:" + recipe, 3600, page);
        }
        return page;
    }

    /** Stands in for many slow database queries. */
    private String build(String recipe) {
        built.incrementAndGet();
        return "How to make " + recipe;
    }

    int pagesBuilt() {
        return built.get();
    }
}
