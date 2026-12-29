package com.jk.explore.infra.avro;

import java.nio.charset.StandardCharsets;
import java.util.Map;
import org.apache.avro.Schema;

/** Gardeners all over the country send each other seeds, with a small form in every packet. */
public final class SeedExchange {

    private SeedExchange() {
    }

    public static void main(String[] args) throws Exception {
        System.out.print(run());
    }

    public static String run() throws Exception {
        Story story = new Story();
        FormOffice office = new FormOffice();
        Post post = new Post(office);

        story.moment("EVERYTHING WRITTEN OUT");
        String json = "{\"plant\":\"tomato\",\"seeds\":25}";
        story.say("as text, with all names: " + json.getBytes(StandardCharsets.UTF_8).length + " bytes");

        story.moment("A FORM BOTH SIDES KNOW");
        byte[] old = post.pack(Forms.FIRST, Map.of("plant", "tomato", "seeds", 25));
        story.say("only the values, and the number of the form: " + old.length + " bytes");
        story.say("unpacked: " + post.unpack(old, Forms.FIRST));

        story.moment("A NEW LINE ON THE FORM");
        story.say("the new form is number " + office.register(Forms.WITH_COLOUR));
        story.say("a new gardener opens an old packet: " + post.unpack(old, Forms.WITH_COLOUR));
        byte[] young = post.pack(Forms.WITH_COLOUR, Map.of("plant", "pepper", "seeds", 10, "colour", "yellow"));
        story.say("an old gardener opens a new packet: " + post.unpack(young, Forms.FIRST));

        story.moment("THE OFFICE SAYS NO");
        story.say("a new line that everybody must fill in: " + tried(office, Forms.MUST_HAVE_MONTH));
        story.say("the number of seeds as a word:          " + tried(office, Forms.SEEDS_AS_TEXT));

        story.moment("A LINE GETS A NEW NAME");
        story.say("'seeds' becomes 'amount', a new gardener reads an old packet: " + post.unpack(old, Forms.NEW_NAME));
        story.say("but an old gardener could not read a new one: " + FormOffice.canRead(Forms.FIRST, Forms.NEW_NAME)
                + ", so the office says: " + tried(office, Forms.NEW_NAME));
        return story.text();
    }

    private static String tried(FormOffice office, Schema form) {
        try {
            return "accepted as number " + office.register(form);
        } catch (IllegalArgumentException refused) {
            return "refused, " + refused.getMessage();
        }
    }
}
