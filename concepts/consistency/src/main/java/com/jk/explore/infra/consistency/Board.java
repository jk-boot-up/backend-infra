package com.jk.explore.infra.consistency;

import java.util.Set;
import java.util.TreeSet;

/** The notice board of one village: when the choir meets, and who will sing. */
final class Board {

    private Notice rehearsal = new Notice("7 o'clock", 0);
    private final Set<String> singers = new TreeSet<>();

    void write(Notice notice) {
        rehearsal = Notice.later(rehearsal, notice);
    }

    Notice read() {
        return rehearsal;
    }

    /** For somebody who has already seen something newer: rather say "not yet" than show an old notice. */
    String readAtLeast(int time) {
        return rehearsal.time() >= time ? rehearsal.text() : "not yet, please wait";
    }

    void join(String singer) {
        singers.add(singer);
    }

    Set<String> singers() {
        return singers;
    }

    /** Two boards tell each other what they know. Names are only ever added, so none is lost. */
    void meet(Board other) {
        Notice latest = Notice.later(rehearsal, other.rehearsal);
        rehearsal = latest;
        other.rehearsal = latest;
        singers.addAll(other.singers);
        other.singers.addAll(singers);
    }
}
