package com.jk.explore.infra.oauth2;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

/** The login page of the photo album: the only place that ever sees a password. */
final class Gatekeeper {

    static final int TOKEN_MINUTES = 10;
    private static final int CODE_MINUTES = 1;

    /** What a program gets in the end. The note about the person is only there if it was asked for. */
    record Tokens(String access, String refresh, Optional<PersonNote> person) {
    }

    /** OpenID Connect: a note that says who logged in, and for which program the note is meant. */
    record PersonNote(String name, String meantFor) {
    }

    record Access(String owner, Set<String> allowed, String program, int until) {
    }

    private record Code(String owner, String program, String door, Set<String> allowed, String fingerprint, int until) {
    }

    private final Map<String, String> passwords = Map.of("Olga", "for-this-lab-only");
    private final Map<String, String> doors = new HashMap<>();
    private final Map<String, Code> codes = new HashMap<>();
    private final Map<String, Access> tokens = new HashMap<>();
    private final Map<String, Access> refreshTokens = new HashMap<>();

    /** Every program tells beforehand to which address the answer may be sent. */
    void register(String program, String door) {
        doors.put(program, door);
    }

    /** The owner logs in here and says yes. The program gets a short code, sent to its own door. */
    String sayYes(String owner, String password, String program, String door, Set<String> allowed, String fingerprint, int now) {
        if (!door.equals(doors.get(program))) {
            throw new Refused("this is not the door of " + program);
        }
        if (!password.equals(passwords.get(owner))) {
            throw new Refused("wrong password");
        }
        String code = Secrets.random();
        codes.put(code, new Code(owner, program, door, allowed, fingerprint, now + CODE_MINUTES));
        return code;
    }

    /** The code is exchanged for a token, once, and only by the one who began. */
    Tokens exchange(String code, String program, String secretText, int now) {
        Code known = codes.remove(code);
        if (known == null || now > known.until() || !known.program().equals(program)) {
            throw new Refused("unknown code");
        }
        if (!known.fingerprint().equals(Secrets.fingerprint(secretText))) {
            throw new Refused("you did not begin this");
        }
        return handOut(new Access(known.owner(), known.allowed(), program, now + TOKEN_MINUTES));
    }

    /** A new token without asking the owner again. The old refresh token stops working. */
    Tokens refresh(String refreshToken, int now) {
        Access old = refreshTokens.remove(refreshToken);
        if (old == null) {
            throw new Refused("unknown refresh token");
        }
        return handOut(new Access(old.owner(), old.allowed(), old.program(), now + TOKEN_MINUTES));
    }

    private Tokens handOut(Access access) {
        String token = Secrets.random();
        String refresh = Secrets.random();
        tokens.put(token, access);
        refreshTokens.put(refresh, access);
        Optional<PersonNote> person = access.allowed().contains("openid")
                ? Optional.of(new PersonNote(access.owner(), access.program())) : Optional.empty();
        return new Tokens(token, refresh, person);
    }

    /** The owner changes her mind about one program. All others keep working. */
    void takeBack(String owner, String program) {
        tokens.values().removeIf(access -> access.owner().equals(owner) && access.program().equals(program));
        refreshTokens.values().removeIf(access -> access.owner().equals(owner) && access.program().equals(program));
    }

    Optional<Access> look(String token, int now) {
        return Optional.ofNullable(tokens.get(token)).filter(access -> now < access.until());
    }

    static final class Refused extends RuntimeException {

        private static final long serialVersionUID = 1L;

        Refused(String why) {
            super(why);
        }
    }
}
