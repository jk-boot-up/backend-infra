package com.jk.explore.infra.toxiproxy;

import eu.rekawek.toxiproxy.Proxy;
import eu.rekawek.toxiproxy.ToxiproxyClient;
import eu.rekawek.toxiproxy.model.ToxicDirection;
import java.time.Duration;
import org.testcontainers.Testcontainers;
import org.testcontainers.containers.GenericContainer;

/** A station in the ice reports the temperature to an institute at home, over a line that is rarely good. */
public final class PolarStation {

    private static final Duration PATIENT = Duration.ofSeconds(20);
    private static final Duration SHORT = Duration.ofSeconds(1);

    private PolarStation() {
    }

    public static void main(String[] args) throws Exception {
        System.out.print(run());
        System.exit(0);
    }

    public static String run() throws Exception {
        Story story = new Story();
        try (Home home = new Home(false); Home carefulHome = new Home(true)) {
            Testcontainers.exposeHostPorts(carefulHome.port());
            try (GenericContainer<?> server = Servers.toxiproxy(home.port())) {
                ToxiproxyClient control = new ToxiproxyClient("127.0.0.1", server.getMappedPort(Servers.CONTROL));
                Proxy line = control.createProxy("line", "0.0.0.0:" + Servers.LINE, "host.testcontainers.internal:" + home.port());
                String address = "http://127.0.0.1:" + server.getMappedPort(Servers.LINE);
                Radio radio = new Radio(address, PATIENT);

                story.moment("A PERFECT LINE");
                story.say("minus 31 degrees, heard: " + radio.send("report 1: -31"));
                story.say("at home they have: " + home.arrived());

                story.moment("A SLOW LINE");
                line.toxics().latency("far-away", ToxicDirection.DOWNSTREAM, 3000);
                long before = System.nanoTime();
                boolean heard = radio.send("report 2: -32");
                boolean longer = Duration.ofNanos(System.nanoTime() - before).compareTo(Duration.ofMillis(2900)) > 0;
                story.say("heard: " + heard + ", but the radio was busy for 3 seconds: " + longer);
                line.toxics().get("far-away").remove();

                story.moment("NOBODY HANGS UP");
                line.toxics().timeout("silence", ToxicDirection.DOWNSTREAM, 0);
                before = System.nanoTime();
                heard = new Radio(address, SHORT).send("report 3: -33");
                boolean soon = Duration.ofNanos(System.nanoTime() - before).compareTo(Duration.ofSeconds(5)) < 0;
                story.say("no answer and no error, only silence. The radio gives up after a second: " + (!heard && soon));
                line.toxics().get("silence").remove();

                story.moment("THE LINE IS CUT");
                line.disable();
                Radio careful = new Radio(address, SHORT);
                for (int i = 4; i <= 6; i++) {
                    careful.sendOrKeep("report " + i + ": -30");
                }
                story.say("three reports, none gets through, in the notebook: " + careful.waiting());
                line.enable();
                careful.sendNotebook();
                story.say("the line is back, in the notebook: " + careful.waiting());

                story.moment("HEARD, BUT NO THANK YOU");
                int already = home.arrived().size();
                line.toxics().limitData("cut-the-answer", ToxicDirection.DOWNSTREAM, 1);
                boolean first = radio.send("report 7: -35");
                line.toxics().get("cut-the-answer").remove();
                boolean second = radio.send("report 7: -35");
                story.say("no 'thank you' came: " + !first + ", so the station sends it again: " + second);
                story.say("at home, report 7 is written down " + (home.arrived().size() - already) + " times  <- WRONG");

                story.moment("LOOK AT THE NUMBER");
                line.setUpstream("host.testcontainers.internal:" + carefulHome.port());
                line.toxics().limitData("cut-the-answer", ToxicDirection.DOWNSTREAM, 1);
                first = radio.send("report 8: -36");
                line.toxics().get("cut-the-answer").remove();
                second = radio.send("report 8: -36");
                story.say("the same again: " + first + ", then " + second + ", and report 8 is written down " + carefulHome.arrived().size() + " time");
            }
        }
        return story.text();
    }
}
