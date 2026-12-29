package com.jk.explore.infra.grpc;

import com.jk.explore.infra.grpc.contract.ControlRoomGrpc;
import com.jk.explore.infra.grpc.contract.Lift;
import com.jk.explore.infra.grpc.contract.LiftName;
import com.jk.explore.infra.grpc.contract.RadioMessage;
import com.jk.explore.infra.grpc.contract.WindReading;
import com.jk.explore.infra.grpc.contract.WindSummary;
import io.grpc.Status;
import io.grpc.stub.StreamObserver;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/** The server side. Every method of the contract is one Java method here. */
final class ControlRoom extends ControlRoomGrpc.ControlRoomImplBase {

    private final Map<String, Lift> lifts = new ConcurrentHashMap<>();

    ControlRoom() {
        put("Sun Peak", 12, true);
        put("Glacier", 0, false);
    }

    private void put(String name, int waiting, boolean running) {
        lifts.put(name, Lift.newBuilder().setName(name).setPeopleWaiting(waiting).setRunning(running).build());
    }

    @Override
    public void getLift(LiftName request, StreamObserver<Lift> answer) {
        if (request.getName().equals("Fog Valley")) {
            return; // Nobody in Fog Valley ever picks up. The caller has to give up by itself.
        }
        Lift lift = lifts.get(request.getName());
        if (lift == null) {
            answer.onError(Status.NOT_FOUND.withDescription("no lift called " + request.getName()).asRuntimeException());
            return;
        }
        answer.onNext(lift);
        answer.onCompleted();
    }

    @Override
    public void watchLift(LiftName request, StreamObserver<Lift> answer) {
        Lift lift = lifts.get(request.getName());
        for (int waiting : new int[] {12, 30, 4}) {
            answer.onNext(lift.toBuilder().setPeopleWaiting(waiting).build());
        }
        answer.onCompleted();
    }

    @Override
    public StreamObserver<WindReading> reportWind(StreamObserver<WindSummary> answer) {
        return new StreamObserver<>() {
            private int readings;
            private int strongest;

            @Override
            public void onNext(WindReading reading) {
                readings++;
                strongest = Math.max(strongest, reading.getKilometresPerHour());
            }

            @Override
            public void onError(Throwable problem) {
                // The caller went away. There is nobody left to answer.
            }

            @Override
            public void onCompleted() {
                answer.onNext(WindSummary.newBuilder().setReadings(readings).setStrongest(strongest).build());
                answer.onCompleted();
            }
        };
    }

    @Override
    public StreamObserver<RadioMessage> radio(StreamObserver<RadioMessage> answer) {
        return new StreamObserver<>() {
            @Override
            public void onNext(RadioMessage message) {
                String reply = message.getText().contains("snow") ? "a snow plough is on its way" : "understood";
                answer.onNext(RadioMessage.newBuilder().setText(reply).build());
            }

            @Override
            public void onError(Throwable problem) {
                // The caller went away. There is nobody left to answer.
            }

            @Override
            public void onCompleted() {
                answer.onCompleted();
            }
        };
    }
}
