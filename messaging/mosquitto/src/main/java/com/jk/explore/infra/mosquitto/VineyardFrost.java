package com.jk.explore.infra.mosquitto;

import com.jk.explore.infra.mosquitto.Radio.Heard;
import java.util.List;
import org.testcontainers.containers.GenericContainer;

/** A vineyard on a cold night in April: small thermometers on small batteries, and a grower who must not oversleep. */
public final class VineyardFrost {

    private VineyardFrost() {
    }

    public static void main(String[] args) throws Exception {
        System.out.print(run());
        System.exit(0);
    }

    public static String run() throws Exception {
        Story story = new Story();
        try (GenericContainer<?> broker = Servers.mosquitto()) {
            int port = Servers.port(broker);

            story.moment("ONE SHORT LINE");
            try (Radio phone = Radio.on("phone", port).listenTo("vineyard/north/temperature");
                    Radio north = Radio.on("north", port)) {
                north.say("vineyard/north/temperature", "4");
                story.say("the phone hears: " + phone.hear(heard -> true));
            }

            story.moment("A TREE OF NAMES");
            try (Radio office = Radio.on("office", port).listenTo("vineyard/+/temperature");
                    Radio barn = Radio.on("barn", port).listenTo("vineyard/south/#");
                    Radio devices = Radio.on("devices", port)) {
                devices.say("vineyard/north/temperature", "3");
                devices.say("vineyard/south/temperature", "2");
                devices.say("vineyard/south/wind", "calm");
                devices.say("vineyard/north/end", "end");
                devices.say("vineyard/south/end", "end");
                office.hear(heard -> heard.topic().equals("vineyard/south/temperature"));
                barn.hear(heard -> heard.text().equals("end"));
                story.say("all temperatures:       " + office.all());
                story.say("everything in the south: " + barn.all().subList(0, 2));
            }

            story.moment("THE LAST WORD STAYS");
            try (Radio north = Radio.on("north", port)) {
                north.sayAndKeep("vineyard/north/battery", "80 percent");
                north.sayAndKeep("vineyard/north/battery", "20 percent");
            }
            try (Radio newcomer = Radio.on("new-phone", port).listenTo("vineyard/+/battery")) {
                Heard battery = newcomer.hear(heard -> true);
                story.say("a new phone is switched on, and knows at once: " + battery + ", kept: " + battery.kept());
            }

            story.moment("THE GROWER IS ASLEEP");
            Radio.on("plain-phone", port).listenTo("vineyard/alarm").close();
            Radio.remembered("grower", port).listenTo("vineyard/alarm").close();
            try (Radio south = Radio.on("south", port)) {
                south.say("vineyard/alarm", "frost, minus 1");
                south.say("vineyard/alarm", "frost, minus 2");
            }
            try (Radio plain = Radio.on("plain-phone", port).listenTo("vineyard/alarm"); Radio grower = Radio.remembered("grower", port)) {
                grower.hear(heard -> heard.text().endsWith("minus 2"));
                story.say("a phone that nobody remembers: " + plain.all().size() + " alarms");
                story.say("the grower's phone, the alarms have waited: " + texts(grower.all()));
            }

            story.moment("LAST WORDS");
            try (Radio grower = Radio.on("grower-tablet", port).listenTo("vineyard/west/state")) {
                Radio west = Radio.withLastWords("west", port, "vineyard/west/state", "gone without a goodbye");
                west.sayAndKeep("vineyard/west/state", "here");
                story.say("the thermometer in the west: " + grower.hear(heard -> true).text());
                west.die();
                story.say("its battery is empty, the broker says for it: " + grower.hear(heard -> true).text());
            }

            story.moment("THE LAMPS GO ON");
            try (Radio lamps = Radio.on("lamps", port).listenTo("vineyard/lamps/set");
                    Radio grower = Radio.on("grower-phone", port).listenTo("vineyard/lamps/state")) {
                grower.say("vineyard/lamps/set", "on");
                String order = lamps.hear(heard -> true).text();
                lamps.sayAndKeep("vineyard/lamps/state", order);
                story.say("the grower asks for light, the lamps answer: " + grower.hear(heard -> true).text());
            }
        }
        return story.text();
    }

    private static List<String> texts(List<Heard> all) {
        return all.stream().map(Heard::text).toList();
    }
}
