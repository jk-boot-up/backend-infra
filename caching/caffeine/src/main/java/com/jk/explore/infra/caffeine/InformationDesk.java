package com.jk.explore.infra.caffeine;

import com.github.benmanes.caffeine.cache.Caffeine;
import com.github.benmanes.caffeine.cache.LoadingCache;
import com.github.benmanes.caffeine.cache.Ticker;
import com.github.benmanes.caffeine.cache.stats.CacheStats;
import java.time.Duration;

/** Answers gate questions from its card, and phones the tower only when the card has no answer. */
final class InformationDesk {

    private final ControlTower tower;
    private final LoadingCache<String, String> card;

    InformationDesk(ControlTower tower, int maximumAnswers, Duration keepFor, Ticker clock) {
        this.tower = tower;
        this.card = Caffeine.newBuilder()
                .maximumSize(maximumAnswers)
                .expireAfterWrite(keepFor)
                .ticker(clock)
                .executor(Runnable::run)
                .recordStats()
                .build(tower::gateOf);
    }

    String gate(String flight) {
        return card.get(flight);
    }

    /** The tower first, then the card, so the next question gets the new answer. */
    void gateChanged(String flight, String gate) {
        tower.assign(flight, gate);
        card.invalidate(flight);
    }

    boolean remembers(String flight) {
        return card.asMap().containsKey(flight);
    }

    long answersOnCard() {
        card.cleanUp();
        return card.estimatedSize();
    }

    CacheStats stats() {
        return card.stats();
    }
}
