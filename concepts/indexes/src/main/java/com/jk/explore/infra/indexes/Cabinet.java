package com.jk.explore.infra.indexes;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.function.Predicate;

/** All cards, in the order in which they came in. Fifty cards fit on a page, and only whole pages can be read. */
final class Cabinet {

    static final int CARDS_ON_A_PAGE = 50;

    private final List<Thing> cards = new ArrayList<>();

    void add(Thing thing) {
        cards.add(thing);
    }

    List<Thing> cards() {
        return cards;
    }

    int pages() {
        return Math.ceilDiv(cards.size(), CARDS_ON_A_PAGE);
    }

    /** Looks at every card. The number of pages is always the same, whatever you look for. */
    Found lookEverywhere(Predicate<Thing> wanted) {
        return new Found((int) cards.stream().filter(wanted).count(), pages());
    }

    /** Fetches the cards at these places. A page that holds several of them is read once. */
    Found fetch(Collection<Integer> places, int pagesSoFar) {
        long pages = places.stream().map(place -> place / CARDS_ON_A_PAGE).distinct().count();
        return new Found(places.size(), pagesSoFar + (int) pages);
    }

    /** How many cards were found, and how many pages were read for it. */
    record Found(int cards, int pages) {
        @Override
        public String toString() {
            return cards + (cards == 1 ? " card, " : " cards, ") + pages + " pages read";
        }
    }
}
