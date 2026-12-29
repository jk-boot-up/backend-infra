package com.jk.explore.infra.jwt;

import java.security.GeneralSecurityException;
import java.util.HashSet;
import java.util.Set;

/** A ride with a rule about age. It looks at the pass, and does not call anybody. */
final class Ride {

    private final Stamp stamp;
    private final int fromAge;
    private final Set<String> notWelcome = new HashSet<>();

    Ride(Stamp stamp, int fromAge) {
        this.stamp = stamp;
        this.fromAge = fromAge;
    }

    /** The short list of passes that do not count any more, although they have not run out yet. */
    void doNotAccept(String token) {
        notWelcome.add(token);
    }

    String mayRide(String token, int now) throws GeneralSecurityException {
        String[] parts = token.split("\\.", -1);
        if (parts.length != 3) {
            return "no, this is not a pass";
        }
        // The ride decides which kind of stamp it accepts. It never lets the pass choose.
        if (!Pass.decode(parts[0]).contains("\"alg\":\"" + stamp.name() + "\"")) {
            return "no, wrong kind of stamp";
        }
        if (!stamp.isGenuine(parts[0] + "." + parts[1], parts[2])) {
            return "no, the stamp does not fit";
        }
        Pass pass = Pass.read(token);
        if (now >= pass.validUntil()) {
            return "no, the pass has run out";
        }
        if (notWelcome.contains(token)) {
            return "no, this pass is on the list";
        }
        return pass.age() >= fromAge ? "yes, have fun" : "no, too young";
    }
}
