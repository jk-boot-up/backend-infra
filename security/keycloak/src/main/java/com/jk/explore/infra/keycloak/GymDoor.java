package com.jk.explore.infra.keycloak;

import com.nimbusds.jose.JOSEException;
import com.nimbusds.jose.JWSAlgorithm;
import com.nimbusds.jose.jwk.JWKSet;
import com.nimbusds.jose.jwk.source.ImmutableJWKSet;
import com.nimbusds.jose.proc.BadJOSEException;
import com.nimbusds.jose.proc.JWSVerificationKeySelector;
import com.nimbusds.jose.proc.SecurityContext;
import com.nimbusds.jwt.JWTClaimsSet;
import com.nimbusds.jwt.proc.DefaultJWTClaimsVerifier;
import com.nimbusds.jwt.proc.DefaultJWTProcessor;
import java.text.ParseException;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** A door that checks passes by itself. It only needs the reception desk's public keys. */
final class GymDoor {

    private final DefaultJWTProcessor<SecurityContext> checker = new DefaultJWTProcessor<>();

    GymDoor(String issuer, JWKSet publicKeys) {
        checker.setJWSKeySelector(new JWSVerificationKeySelector<>(JWSAlgorithm.RS256, new ImmutableJWKSet<>(publicKeys)));
        checker.setJWTClaimsSetVerifier(new DefaultJWTClaimsVerifier<>("gym-door",
                new JWTClaimsSet.Builder().issuer(issuer).build(), Set.of("sub", "exp")));
    }

    /** Signature, issuer, audience and time are checked first, the role last. */
    String open(String pass, String neededRole) {
        try {
            JWTClaimsSet claims = checker.process(pass, null);
            return roles(claims).contains(neededRole) ? "OPEN" : "CLOSED, no " + neededRole;
        } catch (BadJOSEException | JOSEException | ParseException e) {
            return "CLOSED, this pass is not real";
        }
    }

    static List<String> roles(JWTClaimsSet claims) throws ParseException {
        Map<String, Object> access = claims.getJSONObjectClaim("realm_access");
        return ((List<?>) access.get("roles")).stream().map(String::valueOf)
                .filter(role -> List.of("member", "trainer", "cleaner").contains(role)).sorted().toList();
    }
}
