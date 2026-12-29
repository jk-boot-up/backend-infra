package com.jk.explore.infra.indexes;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.function.Function;

/**
 * An index: a list on the side, sorted by some words of the card, that says where the card is.
 * It has pages too, and above them small signposts, so that the right page is found in a few steps.
 */
final class SortedList {

    static final int LINES_ON_A_PAGE = 100;

    private final List<Line> lines = new ArrayList<>();

    SortedList(Cabinet cabinet, Function<Thing, String> words) {
        List<Thing> cards = cabinet.cards();
        for (int place = 0; place < cards.size(); place++) {
            lines.add(new Line(words.apply(cards.get(place)), place));
        }
        lines.sort(Comparator.comparing(Line::words));
    }

    /** Everything that begins with these words. They stand next to each other, because the list is sorted. */
    Hit find(String beginning) {
        int first = firstNotBefore(beginning);
        int last = first;
        List<Integer> places = new ArrayList<>();
        while (last < lines.size() && lines.get(last).words().startsWith(beginning)) {
            places.add(lines.get(last++).place());
        }
        int listPages = Math.max(last - 1, first) / LINES_ON_A_PAGE - first / LINES_ON_A_PAGE + 1;
        return new Hit(places, signposts() + listPages);
    }

    int pages() {
        return Math.ceilDiv(lines.size(), LINES_ON_A_PAGE);
    }

    /** One signpost page can point to a hundred pages below it. */
    private int signposts() {
        int levels = 0;
        for (int pages = pages(); pages > 1; pages = Math.ceilDiv(pages, LINES_ON_A_PAGE)) {
            levels++;
        }
        return levels;
    }

    private int firstNotBefore(String words) {
        int low = 0;
        int high = lines.size();
        while (low < high) {
            int middle = (low + high) >>> 1;
            if (lines.get(middle).words().compareTo(words) < 0) {
                low = middle + 1;
            } else {
                high = middle;
            }
        }
        return low;
    }

    private record Line(String words, int place) {
    }

    /** Where the cards are, and how many pages of the list were read to know that. */
    record Hit(List<Integer> places, int pages) {
    }
}
