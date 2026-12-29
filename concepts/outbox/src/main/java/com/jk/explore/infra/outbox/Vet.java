package com.jk.explore.infra.outbox;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** Another system. It receives letters, and may keep a list of the numbers it has already dealt with. */
final class Vet {

    private final boolean checksNumbers;
    private final Set<Long> seen = new HashSet<>();
    private final List<String> appointments = new ArrayList<>();
    private int letters;

    Vet(boolean checksNumbers) {
        this.checksNumbers = checksNumbers;
    }

    void receive(Shelter.Letter letter) {
        letters++;
        if (checksNumbers && !seen.add(letter.number())) {
            return;
        }
        appointments.add(letter.text());
    }

    int letters() {
        return letters;
    }

    List<String> appointments() {
        return List.copyOf(appointments);
    }
}
