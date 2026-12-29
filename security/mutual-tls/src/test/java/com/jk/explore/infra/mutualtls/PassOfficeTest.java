package com.jk.explore.infra.mutualtls;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

import java.util.Set;
import org.junit.jupiter.api.Test;

class PassOfficeTest {

    @Test
    void bothSidesMustBeKnown() throws Exception {
        PassOffice office = new PassOffice("Office");
        PassOffice other = new PassOffice("Other");
        try (Laboratory lab = new Laboratory(PassOffice.equip(office.issue("lab", 1), office), Set.of("pharmacy"))) {
            assertEquals(Laboratory.RESULT, Caller.ask(lab.port(), PassOffice.equip(office.issue("pharmacy", 1), office)));
            assertEquals("no conversation", Caller.ask(lab.port(), PassOffice.equip(office.issue("pharmacy", 1), other)));
            assertEquals("not for you", Caller.ask(lab.port(), PassOffice.equip(office.issue("bakery", 1), office)));
        }
    }

    @Test
    void nothingReadableIsOnTheWire() throws Exception {
        PassOffice office = new PassOffice("Office");
        try (Laboratory lab = new Laboratory(PassOffice.equip(office.issue("lab", 1), office), Set.of("pharmacy"));
                Eavesdropper ear = new Eavesdropper(lab.port())) {
            assertEquals(Laboratory.RESULT, Caller.ask(ear.port(), PassOffice.equip(office.issue("pharmacy", 1), office)));
            assertFalse(ear.hasRead("blood"));
        }
    }
}
