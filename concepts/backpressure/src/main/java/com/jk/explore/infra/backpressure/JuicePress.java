package com.jk.explore.infra.backpressure;

import com.jk.explore.infra.backpressure.Orchard.WhenFull;

/** An apple orchard in autumn: the pickers fill five baskets a minute, the juice press empties three. */
public final class JuicePress {

    private JuicePress() {
    }

    public static void main(String[] args) throws Exception {
        System.out.print(run());
    }

    public static String run() throws Exception {
        Story story = new Story();

        story.moment("TWO SPEEDS");
        story.say("picked every minute: " + Orchard.PICKED + " baskets, pressed every minute: " + Orchard.PRESSED);
        for (int hours : new int[] {1, 4, 8}) {
            Orchard orchard = new Orchard(Orchard.NO_LIMIT, WhenFull.PICKERS_WAIT).work(hours * 60);
            story.say("after " + hours + (hours == 1 ? " hour: " : " hours: ") + orchard.highest() + " baskets on the pile, the oldest waited "
                    + orchard.longestWait() + " minutes");
        }

        story.moment("A FULL PILE MEANS STOP");
        Orchard waiting = new Orchard(20, WhenFull.PICKERS_WAIT).work(480);
        story.say("room for 20 baskets, then the pickers pause: " + waiting.highest() + " on the pile, the oldest waited "
                + waiting.longestWait() + " minutes");

        story.moment("NOT ONE BASKET LESS");
        Orchard endless = new Orchard(Orchard.NO_LIMIT, WhenFull.PICKERS_WAIT).work(480);
        story.say("juice from the endless pile: " + endless.pressed() + " baskets, with the small pile: " + waiting.pressed() + " baskets");
        story.say("still fresh on the tree: " + waiting.notPicked() + " baskets");

        story.moment("OR THROW THE OLDEST AWAY");
        Orchard fresh = new Orchard(20, WhenFull.OLDEST_IS_THROWN_AWAY).work(480);
        story.say("the pickers cannot stop: " + fresh.pressed() + " baskets pressed, " + fresh.thrownAway() + " thrown away");

        story.moment("THE PRESS SAYS HOW MANY");
        AskedPickers pickers = new AskedPickers();
        AskingPress press = new AskingPress(3, 12);
        pickers.subscribe(press);
        story.say("it asks for 3 baskets at a time, and gets: " + press.received());
        story.say("asked for " + press.asked() + ", picked " + pickers.picked() + ", nothing is waiting anywhere");
        return story.text();
    }
}
