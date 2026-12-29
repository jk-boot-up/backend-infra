package com.jk.explore.infra.avro;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Map;
import org.junit.jupiter.api.Test;

class FormOfficeTest {

    private final FormOffice office = new FormOffice();

    @Test
    void theSameFormKeepsItsNumber() {
        assertEquals(1, office.register(Forms.FIRST));
        assertEquals(2, office.register(Forms.WITH_COLOUR));
        assertEquals(1, office.register(Forms.FIRST));
    }

    @Test
    void aFormThatLeavesSomebodyBehindIsRefused() {
        office.register(Forms.FIRST);
        assertThrows(IllegalArgumentException.class, () -> office.register(Forms.MUST_HAVE_MONTH));
        assertThrows(IllegalArgumentException.class, () -> office.register(Forms.SEEDS_AS_TEXT));
    }

    @Test
    void oldAndNewReadersUnderstandEachOther() throws Exception {
        Post post = new Post(office);
        byte[] old = post.pack(Forms.FIRST, Map.of("plant", "bean", "seeds", 3));
        byte[] young = post.pack(Forms.WITH_COLOUR, Map.of("plant", "bean", "seeds", 3, "colour", "red"));
        assertEquals("unknown", post.unpack(old, Forms.WITH_COLOUR).get("colour").toString());
        assertEquals(3, post.unpack(young, Forms.FIRST).get("seeds"));
        assertTrue(young.length < 20);
    }
}
