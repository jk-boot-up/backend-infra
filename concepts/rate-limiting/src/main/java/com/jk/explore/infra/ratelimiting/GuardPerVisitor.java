package com.jk.explore.infra.ratelimiting;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Supplier;

/** Everybody has an own limit, so one wild visitor cannot use up the turns of the others. */
final class GuardPerVisitor {

    private final Supplier<Guard> newGuard;
    private final Map<String, Guard> guards = new HashMap<>();

    GuardPerVisitor(Supplier<Guard> newGuard) {
        this.newGuard = newGuard;
    }

    boolean mayPass(String visitor, long now) {
        return guards.computeIfAbsent(visitor, name -> newGuard.get()).mayPass(now);
    }
}
