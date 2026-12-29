package com.jk.explore.infra.oauth2;

import com.jk.explore.infra.oauth2.Gatekeeper.PersonNote;
import com.jk.explore.infra.oauth2.Gatekeeper.Refused;
import com.jk.explore.infra.oauth2.Gatekeeper.Tokens;
import java.util.Set;
import java.util.function.Supplier;

/** Olga wants a calendar with her holiday photos. The calendar shop needs the photos, but not her password. */
public final class PhotoAlbum {

    private static final String PASSWORD = "for-this-lab-only";
    private static final String SHOP = "calendar shop";
    private static final String SHOP_DOOR = "https://calendars.example/back";

    private PhotoAlbum() {
    }

    public static void main(String[] args) {
        System.out.print(run());
    }

    public static String run() {
        Story story = new Story();
        Gatekeeper gatekeeper = new Gatekeeper();
        gatekeeper.register(SHOP, SHOP_DOOR);
        Album album = new Album(gatekeeper);

        story.moment("HERE IS MY PASSWORD");
        story.say("with Olga's password, the shop can see, change and delete everything, for ever");
        story.say("and the only way to stop it is a new password, for all programs at once");

        story.moment("ASK OLGA FIRST");
        String secretText = Secrets.random();
        Set<String> onlyLooking = Set.of("photos.read");
        String code = gatekeeper.sayYes("Olga", PASSWORD, SHOP, SHOP_DOOR, onlyLooking, Secrets.fingerprint(secretText), 0);
        story.say("Olga types her password at the album, not in the shop, and says yes");
        Tokens tokens = gatekeeper.exchange(code, SHOP, secretText, 0);
        story.say("the shop gets a code, and exchanges it for a token: " + album.show(tokens.access(), 1));

        story.moment("ONLY LOOKING");
        story.say("the shop tries to delete the cake: " + album.delete("cake", tokens.access(), 1));

        story.moment("SOMEBODY STEALS THE CODE");
        String mine = Secrets.random();
        String stolen = gatekeeper.sayYes("Olga", PASSWORD, SHOP, SHOP_DOOR, onlyLooking, Secrets.fingerprint(mine), 2);
        story.say("a thief has the code, but not the secret text: " + tried(() -> gatekeeper.exchange(stolen, SHOP, "a guess", 2)));
        story.say("the code was used once, now it is worth nothing: " + tried(() -> gatekeeper.exchange(stolen, SHOP, mine, 2)));

        story.moment("THE WRONG DOOR");
        story.say("a false link wants the code sent somewhere else: " + tried(() -> gatekeeper.sayYes("Olga", PASSWORD, SHOP,
                "https://thief.example/back", onlyLooking, Secrets.fingerprint("x"), 3)));

        story.moment("THE TOKEN RUNS OUT");
        int later = Gatekeeper.TOKEN_MINUTES;
        story.say("ten minutes later: " + album.show(tokens.access(), later));
        Tokens fresh = gatekeeper.refresh(tokens.refresh(), later);
        story.say("the shop gets a new one, Olga is not disturbed: " + album.show(fresh.access(), later));
        story.say("the old refresh token once more: " + tried(() -> gatekeeper.refresh(tokens.refresh(), later)));

        story.moment("OLGA CHANGES HER MIND");
        gatekeeper.takeBack("Olga", SHOP);
        story.say("she takes the permission back, her password stays the same: " + album.show(fresh.access(), later));
        story.say("the shop asks for a new token: " + tried(() -> gatekeeper.refresh(fresh.refresh(), later)));

        story.moment("WHO ARE YOU");
        String text = Secrets.random();
        String loginCode = gatekeeper.sayYes("Olga", PASSWORD, SHOP, SHOP_DOOR, Set.of("openid"), Secrets.fingerprint(text), 20);
        PersonNote note = gatekeeper.exchange(loginCode, SHOP, text, 20).person().orElseThrow();
        story.say("the shop only wants to know who is there: " + note.name());
        story.say("the note is meant for the " + note.meantFor() + ", a book shop accepts it: " + note.meantFor().equals("book shop"));
        return story.text();
    }

    private static String tried(Supplier<?> step) {
        try {
            step.get();
            return "it works";
        } catch (Refused refused) {
            return "refused, " + refused.getMessage();
        }
    }
}
