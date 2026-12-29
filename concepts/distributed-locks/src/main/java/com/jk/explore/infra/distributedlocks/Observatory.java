package com.jk.explore.infra.distributedlocks;

import com.jk.explore.infra.distributedlocks.KeyHook.Key;

/** One telescope on a mountain, and astronomers who all want to use it in the same clear night. */
public final class Observatory {

    private Observatory() {
    }

    public static void main(String[] args) {
        System.out.print(run());
    }

    public static String run() {
        Story story = new Story();

        story.moment("NOBODY ASKS");
        Telescope telescope = new Telescope();
        telescope.turnTo("Saturn");
        telescope.turnTo("Mars");
        story.say("Ada turns it to Saturn, Ben turns it to Mars, Ada takes a photo of: " + telescope.photo());

        story.moment("ONE KEY ON THE HOOK");
        KeyHook hook = new KeyHook();
        Key ada = hook.take("Ada", 0, KeyHook.FOR_EVER).orElseThrow();
        story.say("Ada has the key, Ben gets one: " + hook.take("Ben", 5, KeyHook.FOR_EVER).isPresent());
        hook.giveBack(ada);
        story.say("Ada gives it back, Ben gets one: " + hook.take("Ben", 20, KeyHook.FOR_EVER).isPresent());

        story.moment("THE KEY IS IN THE SNOW");
        hook = new KeyHook();
        hook.take("Ada", 0, KeyHook.FOR_EVER);
        story.say("Ada loses it on the way home, Ben gets one a day later: " + hook.take("Ben", 24 * 60, 30).isPresent());
        hook = new KeyHook();
        hook.take("Ada", 0, 30);
        story.say("a key for 30 minutes only, Ben gets one after 29: " + hook.take("Ben", 29, 30).isPresent()
                + ", after 30: " + hook.take("Ben", 30, 30).isPresent());

        story.moment("ADA FALLS ASLEEP");
        hook = new KeyHook();
        telescope = new Telescope();
        hook.take("Ada", 0, 30);
        telescope.turnTo("Saturn");
        hook.take("Ben", 40, 30);
        telescope.turnTo("Mars");
        telescope.turnTo("Jupiter");
        story.say("Ada sleeps for 40 minutes, Ben has the key now, Ada wakes up and still thinks it is her turn");
        story.say("Ben wanted Mars, his photo shows: " + telescope.photo());

        story.moment("A NUMBER ON EVERY KEY");
        hook = new KeyHook();
        telescope = new Telescope();
        Key old = hook.take("Ada", 0, 30).orElseThrow();
        telescope.turnTo("Saturn", old);
        Key young = hook.take("Ben", 40, 30).orElseThrow();
        telescope.turnTo("Mars", young);
        story.say("Ada has key " + old.number() + ", Ben has key " + young.number());
        story.say("the telescope listens to Ada: " + telescope.turnTo("Jupiter", old) + ", Ben's photo shows: " + telescope.photo());

        story.moment("NOT YOUR KEY");
        hook.clear();
        story.say("Ada clears the hook although Ben is working, Cleo gets a key: " + hook.take("Cleo", 45, 30).isPresent() + "  <- TWO AT ONCE");
        hook = new KeyHook();
        old = hook.take("Ada", 0, 30).orElseThrow();
        hook.take("Ben", 40, 30);
        story.say("the hook looks at the number first, it accepts Ada's old key: " + hook.giveBack(old)
                + ", Cleo gets a key: " + hook.take("Cleo", 45, 30).isPresent());
        return story.text();
    }
}
