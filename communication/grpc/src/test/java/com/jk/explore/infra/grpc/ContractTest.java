package com.jk.explore.infra.grpc;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

import com.jk.explore.infra.grpc.contract.Lift;
import com.jk.explore.infra.grpc.contract.LiftWithHeating;
import org.junit.jupiter.api.Test;

class ContractTest {

    @Test
    void anOldProgramCanReadANewMessage() throws Exception {
        LiftWithHeating modern = LiftWithHeating.newBuilder().setName("A").setHeatedSeats(true).build();
        assertEquals("A", Lift.parseFrom(modern.toByteArray()).getName());
    }

    @Test
    void whatWasNeverSentHasADefault() throws Exception {
        Lift old = Lift.newBuilder().setName("A").build();
        assertFalse(LiftWithHeating.parseFrom(old.toByteArray()).getHeatedSeats());
    }

    @Test
    void anOldProgramKeepsWhatItDoesNotUnderstand() throws Exception {
        LiftWithHeating modern = LiftWithHeating.newBuilder().setName("A").setHeatedSeats(true).build();
        Lift passedOn = Lift.parseFrom(modern.toByteArray()).toBuilder().setPeopleWaiting(9).build();
        assertEquals(true, LiftWithHeating.parseFrom(passedOn.toByteArray()).getHeatedSeats());
    }
}
