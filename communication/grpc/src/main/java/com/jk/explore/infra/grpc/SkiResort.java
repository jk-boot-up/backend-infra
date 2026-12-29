package com.jk.explore.infra.grpc;

import com.google.protobuf.InvalidProtocolBufferException;
import com.jk.explore.infra.grpc.contract.ControlRoomGrpc;
import com.jk.explore.infra.grpc.contract.Lift;
import com.jk.explore.infra.grpc.contract.LiftName;
import com.jk.explore.infra.grpc.contract.LiftWithHeating;
import com.jk.explore.infra.grpc.contract.RadioMessage;
import com.jk.explore.infra.grpc.contract.WindReading;
import com.jk.explore.infra.grpc.contract.WindSummary;
import io.grpc.Grpc;
import io.grpc.InsecureChannelCredentials;
import io.grpc.InsecureServerCredentials;
import io.grpc.ManagedChannel;
import io.grpc.Server;
import io.grpc.StatusRuntimeException;
import io.grpc.stub.StreamObserver;
import java.nio.charset.StandardCharsets;
import java.util.Iterator;
import java.util.concurrent.TimeUnit;

/** A ski resort, where lifts and control room speak the same short, strict language. */
public final class SkiResort {

    private SkiResort() {
    }

    public static void main(String[] args) throws Exception {
        System.out.print(run());
    }

    public static String run() throws Exception {
        Story story = new Story();
        Server server = Grpc.newServerBuilderForPort(0, InsecureServerCredentials.create())
                .addService(new ControlRoom()).build().start();
        ManagedChannel line = Grpc.newChannelBuilder("127.0.0.1:" + server.getPort(), InsecureChannelCredentials.create()).build();
        try {
            tell(story, line);
        } finally {
            line.shutdownNow().awaitTermination(5, TimeUnit.SECONDS);
            server.shutdownNow().awaitTermination(5, TimeUnit.SECONDS);
        }
        return story.text();
    }

    private static void tell(Story story, ManagedChannel line) throws Exception {
        ControlRoomGrpc.ControlRoomBlockingStub room = ControlRoomGrpc.newBlockingStub(line);
        ControlRoomGrpc.ControlRoomStub open = ControlRoomGrpc.newStub(line);

        story.moment("A QUESTION, AN ANSWER");
        Lift peak = room.getLift(name("Sun Peak"));
        story.say("Sun Peak: running " + peak.getRunning() + ", people waiting " + peak.getPeopleWaiting());

        story.moment("SHORT WORDS");
        String json = "{\"name\":\"Sun Peak\",\"people_waiting\":12,\"running\":true}";
        story.say("the same answer as JSON text: " + json.getBytes(StandardCharsets.UTF_8).length + " bytes");
        story.say("as gRPC sends it: " + peak.getSerializedSize() + " bytes");

        story.moment("TELL ME WHEN IT CHANGES");
        Iterator<Lift> changes = room.watchLift(name("Sun Peak"));
        StringBuilder seen = new StringBuilder();
        while (changes.hasNext()) {
            seen.append(seen.isEmpty() ? "" : ", ").append(changes.next().getPeopleWaiting());
        }
        story.say("one question, people waiting: " + seen);

        story.moment("MANY READINGS, ONE SUMMARY");
        Inbox<WindSummary> summaries = new Inbox<>();
        StreamObserver<WindReading> mast = open.reportWind(summaries);
        for (int reading = 0; reading < 1000; reading++) {
            mast.onNext(WindReading.newBuilder().setKilometresPerHour(20 + reading % 47).build());
        }
        mast.onCompleted();
        WindSummary wind = summaries.next();
        story.say("readings sent: " + wind.getReadings() + ", one answer: strongest wind " + wind.getStrongest() + " km/h");

        story.moment("BOTH SIDES TALK");
        Inbox<RadioMessage> radio = new Inbox<>();
        StreamObserver<RadioMessage> microphone = open.radio(radio);
        for (String text : new String[] {"Sun Peak here, all well", "snow on the track"}) {
            microphone.onNext(RadioMessage.newBuilder().setText(text).build());
            story.say("lift: " + text + " / control room: " + radio.next().getText());
        }
        microphone.onCompleted();

        story.moment("NOT FOR EVER");
        story.say("Fog Valley never answers, we wait half a second: "
                + problem(room.withDeadlineAfter(500, TimeUnit.MILLISECONDS), "Fog Valley"));
        story.say("a lift that does not exist: " + problem(room, "Moon Lift"));

        story.moment("AN OLD PROGRAM, A NEW LIFT");
        LiftWithHeating modern = LiftWithHeating.newBuilder().setName("Glacier").setPeopleWaiting(3).setRunning(true)
                .setHeatedSeats(true).build();
        story.say("a new program sends 4 facts, an old one reads the 3 it knows: " + readAsOldProgram(modern));
        LiftWithHeating fromOld = LiftWithHeating.parseFrom(peak.toByteArray());
        story.say("an old program sends 3 facts, a new one reads heated seats: " + fromOld.getHeatedSeats());
    }

    private static String readAsOldProgram(LiftWithHeating modern) throws InvalidProtocolBufferException {
        Lift lift = Lift.parseFrom(modern.toByteArray());
        return lift.getName() + ", " + lift.getPeopleWaiting() + " waiting, running " + lift.getRunning();
    }

    private static String problem(ControlRoomGrpc.ControlRoomBlockingStub room, String lift) {
        try {
            return "answered: " + room.getLift(name(lift)).getName();
        } catch (StatusRuntimeException e) {
            return e.getStatus().getCode().toString();
        }
    }

    private static LiftName name(String name) {
        return LiftName.newBuilder().setName(name).build();
    }
}
