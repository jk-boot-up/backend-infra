package com.jk.explore.infra.jwt;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.charset.StandardCharsets;
import java.security.KeyPair;
import java.util.Base64;
import org.junit.jupiter.api.Test;

class RideTest {

    /** The example of RFC 7515, appendix A.1: our HS256 stamp must be the one that everybody else makes. */
    @Test
    void theStampFollowsTheStandard() throws Exception {
        byte[] secret = Base64.getUrlDecoder().decode(
                "AyM1SysPpbyDfgZld3umj1qzKObwVMkoqQ-EstJQLr_T-1qS0gZH75aKtMN3Yj0iPS4hcgUuTwjAzZr1Z9CAow");
        String text = "eyJ0eXAiOiJKV1QiLA0KICJhbGciOiJIUzI1NiJ9"
                + ".eyJpc3MiOiJqb2UiLA0KICJleHAiOjEzMDA4MTkzODAsDQogImh0dHA6Ly9leGFtcGxlLmNvbS9pc19yb290Ijp0cnVlfQ";
        assertEquals("dBjftJeZ4CVP-mB92K27uhbUJU1p1r_wW1gFWFOEjXk", Stamp.oneSecret(secret).stamp(text));
    }

    @Test
    void aStampFromAnotherBoothDoesNotFit() throws Exception {
        KeyPair ours = Stamp.newKeys();
        KeyPair theirs = Stamp.newKeys();
        String token = new Booth(Stamp.twoKeys(theirs.getPublic(), theirs.getPrivate())).handOut(new Pass("Mia", 9, 60));
        assertEquals("no, the stamp does not fit", new Ride(Stamp.twoKeys(ours.getPublic(), null), 3).mayRide(token, 0));
    }

    /** A known trick: stamp with the public key as if it were a shared secret. */
    @Test
    void thePublicKeyIsNotAcceptedAsASecret() throws Exception {
        KeyPair keys = Stamp.newKeys();
        String token = new Booth(Stamp.oneSecret(keys.getPublic().getEncoded())).handOut(new Pass("Mia", 99, 60));
        assertEquals("no, wrong kind of stamp", new Ride(Stamp.twoKeys(keys.getPublic(), null), 3).mayRide(token, 0));
    }

    @Test
    void nonsenseIsNotAPass() throws Exception {
        Ride ride = new Ride(Stamp.oneSecret("secret".getBytes(StandardCharsets.UTF_8)), 3);
        assertTrue(ride.mayRide("hello", 0).startsWith("no"));
    }
}
