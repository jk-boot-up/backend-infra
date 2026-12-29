package com.jk.explore.infra.outbox;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.List;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class CourierTest {

    private Shelter shelter;
    private Vet vet;
    private Courier courier;

    @BeforeEach
    void open() throws Exception {
        shelter = new Shelter("test");
        vet = new Vet(true);
        courier = new Courier(shelter, vet);
    }

    @AfterEach
    void close() throws Exception {
        shelter.close();
    }

    @Test
    void aPowerCutLeavesNeitherAdoptionNorLetter() throws Exception {
        assertThrows(Shelter.PowerCut.class, () -> shelter.adopt("Bella", true));
        assertEquals(0, shelter.adoptions());
        assertEquals(List.of(), shelter.waitingLetters());
    }

    @Test
    void lettersArriveInOrder() throws Exception {
        shelter.adopt("A", false);
        shelter.adopt("B", false);
        courier.round();
        assertEquals(List.of("A has a new home", "B has a new home"), vet.appointments());
    }

    @Test
    void aLetterThatWasNotTickedIsCarriedAgainButCountsOnce() throws Exception {
        shelter.adopt("A", false);
        courier.round(1);
        courier.round();
        assertEquals(2, vet.letters());
        assertEquals(1, vet.appointments().size());
    }

    @Test
    void tidyingUpNeverRemovesAWaitingLetter() throws Exception {
        shelter.adopt("A", false);
        assertEquals(0, shelter.tidyUp());
        assertEquals(1, shelter.waitingLetters().size());
    }
}
