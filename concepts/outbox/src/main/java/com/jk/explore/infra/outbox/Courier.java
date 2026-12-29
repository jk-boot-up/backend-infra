package com.jk.explore.infra.outbox;

import java.sql.SQLException;

/** Empties the tray again and again: carry a letter first, tick it off afterwards. */
final class Courier {

    private final Shelter shelter;
    private final Vet vet;

    Courier(Shelter shelter, Vet vet) {
        this.shelter = shelter;
        this.vet = vet;
    }

    /** Carries every waiting letter, oldest first. */
    int round() throws SQLException {
        return round(Integer.MAX_VALUE);
    }

    /** The same, but the courier falls off the bicycle after delivering this many letters, before the last tick. */
    int round(int fallsAfter) throws SQLException {
        int carried = 0;
        for (Shelter.Letter letter : shelter.waitingLetters()) {
            vet.receive(letter);
            carried++;
            if (carried == fallsAfter) {
                return carried;
            }
            shelter.tick(letter);
        }
        return carried;
    }
}
