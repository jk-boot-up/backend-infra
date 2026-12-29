package com.jk.explore.infra.replication;

import java.util.ArrayList;
import java.util.List;

/** One server with its own full copy of the book. */
final class Hut {

    /** One line in the book. The term says under which leader it was written. */
    record Line(int term, String text) {
    }

    private final String name;
    private final List<Line> book = new ArrayList<>();
    private boolean open = true;
    private int highestTermSeen = 1;

    Hut(String name) {
        this.name = name;
    }

    /** Returns false when nobody answers here, or when the line comes from a leader whose time is over. */
    boolean write(Line line) {
        if (!open || line.term() < highestTermSeen) {
            return false;
        }
        highestTermSeen = line.term();
        book.add(line);
        return true;
    }

    /** Copies everything that is missing. Lines the leader does not have are thrown away. */
    void copyFrom(Hut leader) {
        if (open && leader.open) {
            book.clear();
            book.addAll(leader.book);
            highestTermSeen = Math.max(highestTermSeen, leader.highestTermSeen);
        }
    }

    void promise(int term) {
        highestTermSeen = Math.max(highestTermSeen, term);
    }

    String newest() {
        return book.isEmpty() ? "nothing" : book.getLast().text();
    }

    int lines() {
        return book.size();
    }

    String name() {
        return name;
    }

    boolean isOpen() {
        return open;
    }

    void snowedIn() {
        open = false;
    }

    void reachableAgain() {
        open = true;
    }
}
