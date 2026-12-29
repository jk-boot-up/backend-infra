package com.jk.explore.infra.deadletterqueues;

import com.jk.explore.infra.deadletterqueues.Hospital.OnTheSide;
import com.jk.explore.infra.deadletterqueues.Hospital.Rule;
import com.jk.explore.infra.deadletterqueues.Toy.Trouble;
import java.util.List;

/** Children send in their broken toys. Most are easy, some need patience, and one parcel has no address. */
public final class ToyHospital {

    private static final Toy ROBOT = new Toy("robot", Trouble.NO_ADDRESS);
    private static final List<Toy> TODAY = List.of(new Toy("bear", Trouble.NONE), ROBOT,
            new Toy("duck", Trouble.NO_GLUE_YET), new Toy("train", Trouble.NONE), new Toy("doll", Trouble.NONE));

    private ToyHospital() {
    }

    public static void main(String[] args) {
        System.out.print(run());
    }

    public static String run() {
        Story story = new Story();

        story.moment("ONE PARCEL STOPS EVERYTHING");
        Hospital stuck = day(Rule.TRY_AT_ONCE_FOR_EVER, 60);
        story.say("the robot has no address, and is tried again and again: " + stuck.attempts() + " tries in an hour");
        story.say("repaired: " + stuck.repaired() + ", all others wait behind it");

        story.moment("COME BACK LATER");
        story.say("pauses between the tries: " + Hospital.pause(1) + ", " + Hospital.pause(2) + ", " + Hospital.pause(3) + " minutes");
        Hospital patient = day(Rule.TRY_A_FEW_TIMES, 60);
        story.say("the glue came after 6 minutes, repaired: " + patient.repaired());

        story.moment("A TABLE ON THE SIDE");
        story.say("four tries are enough, on the side table: " + patient.sideTable());

        story.moment("SOME THINGS NEVER GET BETTER");
        Hospital clever = day(Rule.LOOK_AT_THE_REASON, 60);
        story.say("no glue: try again. No address: do not even try. On the side table: " + clever.sideTable());
        story.say("work on the bench: " + patient.attempts() + " tries before, " + clever.attempts() + " now");

        story.moment("SOLVED, AND BACK IN THE LINE");
        OnTheSide robot = clever.sideTable().getFirst();
        clever.sendAgain(robot, new Toy(robot.toy().name(), Trouble.NONE));
        clever.work(60);
        story.say("somebody finds the address, repaired: " + clever.repaired());
        story.say("on the side table: " + clever.sideTable());

        story.moment("NOBODY LOOKS AT THE TABLE");
        Hospital forgotten = new Hospital(new Workbench(6), Rule.LOOK_AT_THE_REASON);
        for (int i = 0; i < 40; i++) {
            forgotten.send(ROBOT);
        }
        forgotten.work(60);
        story.say("the web form forgets every address, on the side table: " + forgotten.sideTable().size() + ", alarm: "
                + (forgotten.sideTable().size() > 10));
        return story.text();
    }

    private static Hospital day(Rule rule, int minutes) {
        Hospital hospital = new Hospital(new Workbench(6), rule);
        TODAY.forEach(hospital::send);
        hospital.work(minutes);
        return hospital;
    }
}
