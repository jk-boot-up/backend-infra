package com.jk.explore.infra.argocd;

/** A theatre where the stage must always look like the newest drawing, whatever happens during the day. */
public final class TheatreStage {

    private TheatreStage() {
    }

    public static void main(String[] args) throws Exception {
        System.out.print(run());
    }

    public static String run() throws Exception {
        Story story = new Story();
        try (Theatre theatre = new Theatre()) {

            story.moment("THE DRAWING AND THE STAGE");
            theatre.draw("the first drawing", "chair=red", "table=brown");
            theatre.startArgo();
            theatre.waitForStage("chair=red, table=brown");
            story.say("in the drawing: a red chair, a brown table");
            story.say("on the stage:   " + theatre.stage());

            story.moment("A NEW DRAWING");
            theatre.draw("a blue chair and a lamp", "chair=blue", "table=brown", "lamp=yellow");
            theatre.lookNow();
            theatre.waitForStage("chair=blue, lamp=yellow, table=brown");
            story.say("nobody touched the stage, only the drawing: " + theatre.stage());

            story.moment("SOMEBODY PAINTS THE CHAIR");
            theatre.somebodyPaints("chair", "green");
            theatre.waitForStage("chair=blue, lamp=yellow, table=brown");
            story.say("a visitor paints it green, a moment later: " + theatre.stage());
            theatre.somebodyTakes("lamp");
            theatre.waitForStage("chair=blue, lamp=yellow, table=brown");
            story.say("somebody takes the lamp away, a moment later: " + theatre.stage());

            story.moment("NO LONGER NEEDED");
            theatre.draw("no table", "chair=blue", "lamp=yellow");
            theatre.lookNow();
            theatre.waitForStage("chair=blue, lamp=yellow");
            story.say("the table is not in the drawing any more: " + theatre.stage());

            story.moment("TAKE IT BACK");
            theatre.takeBack();
            theatre.lookNow();
            theatre.waitForStage("chair=blue, lamp=yellow, table=brown");
            story.say("the director wants the table back: " + theatre.stage());
            story.say("entries in the history: " + theatre.history() + ", nothing was wiped out");

            story.moment("A DRAWING THAT CANNOT BE BUILT");
            theatre.draw("a mistake", "chair=blue", "lamp=yellow", "table=brown", "Big_Sofa=pink");
            theatre.lookNow();
            Theatre.waitUntil(() -> theatre.argoSays().contains("Failed") || theatre.argoSays().contains("Retrying")
                    || theatre.argoSays().contains("invalid"), theatre::argoSays);
            story.say("a name that Kubernetes does not accept, Argo CD says: " + theatre.argoSays().split(" ")[0]);
            story.say("the stage still stands: " + theatre.stage());
        }
        return story.text();
    }
}
