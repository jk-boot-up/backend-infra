package com.jk.explore.infra.distributedlocks;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.jk.explore.infra.distributedlocks.KeyHook.Key;
import org.junit.jupiter.api.Test;

class KeyHookTest {

    private final KeyHook hook = new KeyHook();

    @Test
    void onlyOneAtATime() {
        assertTrue(hook.take("Ada", 0, 10).isPresent());
        assertTrue(hook.take("Ben", 9, 10).isEmpty());
        assertEquals("Ben", hook.take("Ben", 10, 10).orElseThrow().holder());
    }

    @Test
    void anOldKeyCannotFreeTheHook() {
        Key old = hook.take("Ada", 0, 10).orElseThrow();
        Key young = hook.take("Ben", 10, 10).orElseThrow();
        assertFalse(hook.giveBack(old));
        assertTrue(hook.giveBack(young));
    }

    @Test
    void theTelescopeRefusesOldNumbers() {
        Telescope telescope = new Telescope();
        Key old = hook.take("Ada", 0, 10).orElseThrow();
        Key young = hook.take("Ben", 10, 10).orElseThrow();
        assertTrue(telescope.turnTo("Mars", young));
        assertFalse(telescope.turnTo("Saturn", old));
        assertEquals("Mars", telescope.photo());
    }
}
