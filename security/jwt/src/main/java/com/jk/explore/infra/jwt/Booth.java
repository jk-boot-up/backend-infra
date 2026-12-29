package com.jk.explore.infra.jwt;

import java.security.GeneralSecurityException;

/** The ticket booth at the entrance. It checks the age of a child once, and hands out a stamped pass. */
final class Booth {

    private final Stamp stamp;
    private int questions;

    Booth(Stamp stamp) {
        this.stamp = stamp;
    }

    /** The old way: every ride calls the booth for every child. */
    int howOldIs(String child) {
        questions++;
        return child.equals("Mia") ? 9 : 14;
    }

    int questions() {
        return questions;
    }

    /** Three parts with dots between them: how it is stamped, what it says, and the stamp. */
    String handOut(Pass pass) throws GeneralSecurityException {
        String text = Pass.encode("{\"alg\":\"" + stamp.name() + "\",\"typ\":\"JWT\"}") + "." + Pass.encode(pass.json());
        return text + "." + stamp.stamp(text);
    }
}
