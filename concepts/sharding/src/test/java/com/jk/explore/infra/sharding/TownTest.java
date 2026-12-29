package com.jk.explore.infra.sharding;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.junit.jupiter.api.Test;

class TownTest {

    @Test
    void theSameFamilyAlwaysGoesToTheSameOffice() {
        Rule rule = Rule.byHash(4);
        assertEquals(rule.officeOf("Hill-3"), rule.officeOf("Hill-3"));
    }

    @Test
    void whatIsStoredIsFoundAgain() {
        Town town = new Town(4, 10, Rule.byHash(4));
        town.store("Hill-3", 2);
        town.store("Hill-3", 1);
        assertEquals(3, town.parcelsOf("Hill-3"));
    }

    @Test
    void aFullOfficeTakesNoNewFamilyButStillServesItsOwn() {
        PostOffice office = new PostOffice(1);
        assertTrue(office.store("Hill", 1));
        assertFalse(office.store("Reed", 1));
        assertTrue(office.store("Hill", 1));
    }

    @Test
    void aNewOfficeTakesFamiliesButTheOthersNeverSwapAmongThemselves() {
        DrawerPlan plan = new DrawerPlan(1000, 4);
        List<String> families = TownPost.families(1200);
        List<Integer> before = families.stream().map(plan::officeOf).toList();
        plan.addOffice(4);
        for (int i = 0; i < families.size(); i++) {
            int now = plan.officeOf(families.get(i));
            assertTrue(now == before.get(i) || now == 4, families.get(i));
        }
    }
}
