package com.jk.explore.infra.idempotency;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class BankTest {

    private final Bank bank = new Bank(24);

    @Test
    void theSameSlipMovesMoneyOnce() {
        String first = bank.send("1", "Leo", 10);
        assertEquals(first, bank.send("1", "Leo", 10));
        assertEquals(10, bank.coins("Leo"));
    }

    @Test
    void twoSlipsAreTwoGifts() {
        bank.send("1", "Leo", 10);
        bank.send("2", "Leo", 10);
        assertEquals(20, bank.coins("Leo"));
    }

    @Test
    void aNumberCannotBeReusedForAnotherWish() {
        bank.send("1", "Leo", 10);
        assertTrue(bank.send("1", "Mia", 10).startsWith("refused"));
        assertEquals(0, bank.coins("Mia"));
    }

    @Test
    void aNumberIsForgottenWhenItsTimeIsUp() {
        bank.send("1", "Leo", 10);
        bank.hoursPass(24);
        bank.send("1", "Leo", 10);
        assertEquals(20, bank.coins("Leo"));
    }
}
