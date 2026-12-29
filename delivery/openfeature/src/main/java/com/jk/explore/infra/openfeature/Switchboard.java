package com.jk.explore.infra.openfeature;

import dev.openfeature.sdk.EvaluationContext;
import dev.openfeature.sdk.FlagEvaluationDetails;
import dev.openfeature.sdk.Hook;
import dev.openfeature.sdk.HookContext;
import dev.openfeature.sdk.providers.memory.Flag;
import dev.openfeature.sdk.providers.memory.InMemoryProvider;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Predicate;

/** The room with the switches. The rides ask here, and never know who has turned a switch, or why. */
final class Switchboard {

    static final String NEW_RIDE = "new-ride";
    static final String SONG = "song";

    private final InMemoryProvider provider;

    Switchboard() {
        provider = new InMemoryProvider(new HashMap<>(Map.of(NEW_RIDE, onOff(false), SONG, song())));
    }

    InMemoryProvider provider() {
        return provider;
    }

    /** One switch for everybody. */
    void forEverybody(boolean open) {
        provider.updateFlag(NEW_RIDE, onOff(open));
    }

    /** Only for guests who work here. */
    void forStaff() {
        provider.updateFlag(NEW_RIDE, decidedBy(guest -> guest.getValue("staff") != null && guest.getValue("staff").asBoolean()));
    }

    /** For some of a hundred guests. The same guest always gets the same answer, because it is worked out from the name. */
    void forSomeOfAHundred(int percent) {
        provider.updateFlag(NEW_RIDE, decidedBy(guest -> place(guest.getTargetingKey()) < percent));
    }

    /** A place between 0 and 99, spread evenly over all names. */
    static int place(String name) {
        int mixed = name.hashCode() * 0x9E3779B9;
        return Math.floorMod(mixed ^ mixed >>> 15, 100);
    }

    private static Flag<Boolean> onOff(boolean open) {
        return Flag.<Boolean>builder().variant("open", true).variant("closed", false).defaultVariant(open ? "open" : "closed").build();
    }

    private static Flag<Boolean> decidedBy(Predicate<EvaluationContext> rule) {
        return Flag.<Boolean>builder().variant("open", true).variant("closed", false).defaultVariant("closed")
                .contextEvaluator((flag, guest) -> rule.test(guest)).build();
    }

    private static Flag<String> song() {
        return Flag.<String>builder().variant("old", "the old waltz").variant("new", "the pirate song").defaultVariant("old")
                .contextEvaluator((flag, guest) -> place(guest.getTargetingKey() + SONG) < 50 ? "the old waltz" : "the pirate song").build();
    }

    /** Writes down what was asked and what was answered. */
    static final class Diary implements Hook<Object> {

        private final List<String> lines = new ArrayList<>();

        @Override
        public void after(HookContext<Object> question, FlagEvaluationDetails<Object> answer, Map<String, Object> hints) {
            lines.add(question.getFlagKey() + " = " + answer.getValue());
        }

        List<String> lines() {
            return lines;
        }
    }
}
