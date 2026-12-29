package com.jk.explore.infra.opentofu;

import java.util.List;

/** A summer camp is built on a field every year. The plan is written down, and nobody carries it in their head. */
public final class SummerCamp {

    private static final String HOME = "default";

    private SummerCamp() {
    }

    public static void main(String[] args) throws Exception {
        System.out.print(run());
    }

    public static String run() throws Exception {
        Story story = new Story();
        try (Tofu tofu = new Tofu()) {

            story.moment("A PLAN ON PAPER");
            story.say("what would happen: " + tofu.plan());
            story.say("on the field: " + tofu.field(HOME));

            story.moment("BUILD IT");
            tofu.apply();
            story.say("on the field: " + tofu.field(HOME));
            story.say("plates the kitchen needs: " + tofu.must("tofu", "output", "-raw", "plates"));

            story.moment("NOTHING TO DO");
            story.say("the same plan again: " + tofu.plan());

            story.moment("ONE MORE TENT");
            story.say("ask for 4 tents: " + tofu.plan("-var", "tents=4"));
            tofu.apply("-var", "tents=4");
            story.say("on the field: " + tofu.field(HOME));
            story.say("ask for 100 tents: " + (tofu.accepts("tofu", "plan", "-input=false", "-var", "tents=100")
                    ? "fine" : "refused, the field is too small"));

            story.moment("THE STORM");
            tofu.must("rm", "field/default/tent-2.txt");
            story.say("a tent is blown away, on the field: " + tofu.field(HOME));
            story.say("the plan notices it: " + tofu.plan("-var", "tents=4"));
            tofu.apply("-var", "tents=4");
            story.say("repaired: " + tofu.field(HOME));

            story.moment("THE LOST NOTEBOOK");
            tofu.must("mv", "terraform.tfstate", "/tmp/notebook");
            story.say("without its notebook, tofu knows of nothing: " + tofu.plan("-var", "tents=4")
                    + "  <- BUT IT IS ALL THERE");
            tofu.must("mv", "/tmp/notebook", "terraform.tfstate");
            story.say("the notebook is back: " + tofu.plan("-var", "tents=4"));

            story.moment("A SECOND CAMP");
            tofu.must("tofu", "workspace", "new", "-no-color", "by-the-sea");
            tofu.apply("-var", "tents=2");
            List<String> sea = tofu.field("by-the-sea");
            story.say("the same plan, by the sea: " + sea);
            tofu.must("tofu", "workspace", "select", "-no-color", HOME);
            story.say("the first camp has not changed: " + tofu.field(HOME).size() + " things on the field");

            story.moment("PACK UP");
            tofu.destroy();
            story.say("the summer is over, on the field: " + tofu.field(HOME));
            story.say("by the sea, they stay a little longer: " + tofu.field("by-the-sea").size() + " things on the field");
        }
        return story.text();
    }
}
