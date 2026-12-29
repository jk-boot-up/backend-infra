package com.jk.explore.infra.deadletterqueues;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.jk.explore.infra.deadletterqueues.Hospital.Rule;
import com.jk.explore.infra.deadletterqueues.Toy.Trouble;
import java.util.List;
import org.junit.jupiter.api.Test;

class HospitalTest {

    private static Hospital hospital(Rule rule, int glue, Toy... toys) {
        Hospital hospital = new Hospital(new Workbench(glue), rule);
        List.of(toys).forEach(hospital::send);
        hospital.work(100);
        return hospital;
    }

    @Test
    void aShortTroubleIsOverAfterSomePauses() {
        Hospital hospital = hospital(Rule.LOOK_AT_THE_REASON, 5, new Toy("duck", Trouble.NO_GLUE_YET));
        assertEquals(List.of("duck"), hospital.repaired());
        assertTrue(hospital.sideTable().isEmpty());
    }

    @Test
    void aLongTroubleEndsOnTheSideTable() {
        Hospital hospital = hospital(Rule.LOOK_AT_THE_REASON, 1000, new Toy("duck", Trouble.NO_GLUE_YET));
        assertEquals("[duck (no glue, tries: 4)]", hospital.sideTable().toString());
    }

    @Test
    void nothingGetsLost() {
        Hospital hospital = hospital(Rule.TRY_A_FEW_TIMES, 3, new Toy("a", Trouble.NONE), new Toy("b", Trouble.NO_ADDRESS),
                new Toy("c", Trouble.NO_GLUE_YET));
        assertEquals(3, hospital.repaired().size() + hospital.sideTable().size());
    }
}
