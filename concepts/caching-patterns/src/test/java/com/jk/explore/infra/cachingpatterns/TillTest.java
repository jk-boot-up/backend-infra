package com.jk.explore.infra.cachingpatterns;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import java.util.Set;
import java.util.TreeSet;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class TillTest {

    private final Storeroom storeroom = new Storeroom();
    private final Shelf shelf = new Shelf();
    private final Till till = new Till(shelf, storeroom);

    @BeforeEach
    void oneToy() {
        storeroom.setPrice("kite", 12);
        storeroom.walks();
    }

    @Test
    void walksOnlyOnceForTheSameToy() {
        till.price("kite");
        till.price("kite");
        assertEquals(1, storeroom.walks());
    }

    @Test
    void aCrowdCausesOneWalkAndGetsTheSameAnswer() throws Exception {
        Set<Integer> answers = new TreeSet<>(ToyShop.askAtOnce(200, till::priceOneWalk, "kite"));
        assertEquals(Set.of(12), answers);
        assertEquals(1, storeroom.walks());
    }

    @Test
    void aMissingToyIsForgottenAgainAfterFiveMinutes() {
        assertNull(till.priceOrRemembered("dragon"));
        storeroom.setPrice("dragon", 99);
        assertNull(till.priceOrRemembered("dragon"));
        shelf.minutesPass(5);
        assertEquals(99, till.priceOrRemembered("dragon"));
    }

    @Test
    void writeBehindCarriesOnlyTheNewestPrice() {
        WriteBehind later = new WriteBehind(shelf, storeroom);
        later.setPrice("kite", 1);
        later.setPrice("kite", 2);
        later.carryToTheStoreroom();
        assertEquals(1, storeroom.walks());
        assertEquals(2, storeroom.price("kite"));
    }
}
