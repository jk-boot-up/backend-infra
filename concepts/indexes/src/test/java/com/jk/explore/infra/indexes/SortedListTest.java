package com.jk.explore.infra.indexes;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class SortedListTest {

    private final Cabinet cabinet = LostAndFound.fullCabinet();

    @Test
    void everyTicketIsFoundExactlyOnce() {
        SortedList list = new SortedList(cabinet, card -> "%05d".formatted(card.ticket()));
        for (int ticket = 0; ticket < 10_000; ticket += 371) {
            var hit = list.find("%05d".formatted(ticket));
            assertEquals(1, hit.places().size());
            assertEquals(ticket, cabinet.cards().get(hit.places().getFirst()).ticket());
        }
    }

    @Test
    void theListFindsTheSameCardsAsLookingEverywhere() {
        SortedList list = new SortedList(cabinet, Thing::kind);
        assertEquals(cabinet.lookEverywhere(card -> card.kind().equals("toy")).cards(), list.find("toy").places().size());
    }

    @Test
    void somethingThatIsNotThereIsAnsweredQuickly() {
        var hit = new SortedList(cabinet, Thing::kind).find("elephant");
        assertTrue(hit.places().isEmpty());
        assertTrue(hit.pages() <= 3);
    }
}
