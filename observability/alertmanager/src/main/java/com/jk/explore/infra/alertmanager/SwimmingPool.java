package com.jk.explore.infra.alertmanager;

import com.jk.explore.infra.alertmanager.Telephones.Call;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import org.testcontainers.containers.GenericContainer;

/** A large swimming pool with many sensors. Everything rings, and in the end nobody listens any more. */
public final class SwimmingPool {

    private SwimmingPool() {
    }

    public static void main(String[] args) throws Exception {
        System.out.print(run());
        System.exit(0);
    }

    public static String run() throws Exception {
        Story story = new Story();
        try (Telephones phones = new Telephones();
                GenericContainer<?> server = Servers.alertmanager(rules(), phones.port());
                Alarms alarms = new Alarms(Servers.address(server))) {

            story.moment("ONE CALL, NOT TWELVE");
            for (int i = 0; i < 12; i++) {
                alarms.ring("WaterCold", "children", "sensor " + (char) ('A' + i), "warning");
            }
            Call call = phones.waitFor(1).getFirst();
            story.say("alarms: 12, calls: " + phones.calls().size() + ", alarms in this call: " + call.alarms().size());

            story.moment("THE RIGHT TELEPHONE");
            phones.forget();
            alarms.ring("SomebodyFell", "diving", "tower", "danger");
            phones.waitFor(1).forEach(ring -> story.say(ring.toString()));

            story.moment("THE REAL REASON");
            phones.forget();
            alarms.ring("PumpStopped", "sports", "cellar", "warning");
            phones.waitFor(1);
            alarms.ring("WaterCold", "sports", "lane", "warning");
            Thread.sleep(5000);
            story.say("the pump stops, and then the water gets cold:");
            phones.calls().forEach(ring -> story.say(ring.toString()));

            story.moment("WE KNOW, THANK YOU");
            phones.forget();
            alarms.silence("outdoor", "Marta", "we are cleaning it today");
            alarms.ring("PumpStopped", "outdoor", "garden", "warning");
            Thread.sleep(5000);
            story.say("Marta cleans the outdoor pool, calls about it: " + phones.calls().size());

            story.moment("IT IS OVER");
            alarms.over("WaterCold", "sports", "lane", "warning");
            alarms.over("PumpStopped", "sports", "cellar", "warning");
            Call last = phones.waitUntilOver();
            story.say("the pump runs again, " + last.who() + " hears about it: " + last.alarms().contains("PumpStopped (cellar)"));
        }
        return story.text();
    }

    private static String rules() throws IOException {
        try (InputStream file = SwimmingPool.class.getResourceAsStream("/alertmanager/alertmanager.yml")) {
            return new String(file.readAllBytes(), StandardCharsets.UTF_8);
        }
    }
}
