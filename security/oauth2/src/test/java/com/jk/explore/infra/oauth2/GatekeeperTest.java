package com.jk.explore.infra.oauth2;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.jk.explore.infra.oauth2.Gatekeeper.Refused;
import java.util.Set;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class GatekeeperTest {

    private final Gatekeeper gatekeeper = new Gatekeeper();

    @BeforeEach
    void register() {
        gatekeeper.register("shop", "door");
        gatekeeper.register("other", "other door");
    }

    private String code(int now) {
        return gatekeeper.sayYes("Olga", "for-this-lab-only", "shop", "door", Set.of("photos.read"), Secrets.fingerprint("text"), now);
    }

    /** The example of RFC 7636, appendix B. */
    @Test
    void theFingerprintFollowsTheStandard() {
        assertEquals("E9Melhoa2OwvFrEMTJguCHaoeK1t8URWbuGJSstw-cM",
                Secrets.fingerprint("dBjftJeZ4CVP-mB92K27uhbUJU1p1r_wW1gFWFOEjXk"));
    }

    @Test
    void aCodeIsForOneProgramAndForAShortTime() {
        assertThrows(Refused.class, () -> gatekeeper.exchange(code(0), "other", "text", 0));
        assertThrows(Refused.class, () -> gatekeeper.exchange(code(0), "shop", "text", 5));
    }

    @Test
    void aWrongPasswordGivesNoCode() {
        assertThrows(Refused.class, () -> gatekeeper.sayYes("Olga", "guess", "shop", "door", Set.of(), "x", 0));
    }

    @Test
    void takingBackOneProgramLeavesTheOthersAlone() {
        var shop = gatekeeper.exchange(code(0), "shop", "text", 0);
        String otherCode = gatekeeper.sayYes("Olga", "for-this-lab-only", "other", "other door", Set.of("photos.read"), Secrets.fingerprint("t"), 0);
        var other = gatekeeper.exchange(otherCode, "other", "t", 0);
        gatekeeper.takeBack("Olga", "shop");
        assertTrue(gatekeeper.look(shop.access(), 1).isEmpty());
        assertTrue(gatekeeper.look(other.access(), 1).isPresent());
    }
}
