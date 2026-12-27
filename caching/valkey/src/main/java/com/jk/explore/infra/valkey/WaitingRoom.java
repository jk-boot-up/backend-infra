package com.jk.explore.infra.valkey;

import io.valkey.JedisPooled;
import io.valkey.Protocol;
import java.util.List;

/** The day tickets for a big concert go on sale. */
public final class WaitingRoom {

    static final String IMAGE = "valkey/valkey:9.2.2-alpine";

    private WaitingRoom() {
    }

    public static void main(String[] args) throws Exception {
        System.out.print(run());
    }

    public static String run() throws Exception {
        Story story = new Story();
        try (var server = Servers.local(IMAGE, 96, 6379)) {
            server.start();
            try (JedisPooled valkey = new JedisPooled("127.0.0.1", server.getMappedPort(6379))) {
                TicketShop shop = new TicketShop(valkey);

                story.moment("THE QUEUE OUTSIDE");
                List<String> fans = List.of("Mia", "Noah", "Zoe", "Liam", "Emma");
                for (int i = 0; i < fans.size(); i++) {
                    shop.joinLine(fans.get(i), 100 + i);
                }
                story.say("arrived in this order: " + String.join(", ", fans));
                story.say("people in front of Zoe: " + shop.peopleAhead("Zoe"));
                shop.joinLine("Zoe", 999);
                story.say("Zoe reloads the page, people in front of her: " + shop.peopleAhead("Zoe"));

                story.moment("LETTING PEOPLE IN");
                story.say("the first two go in: " + String.join(", ", shop.letIn(2)));
                story.say("people in front of Zoe now: " + shop.peopleAhead("Zoe"));

                story.moment("HOLDING A SEAT");
                story.say("Mia picks seat A1: " + (shop.hold("A1", "Mia", 60_000) ? "held for her" : "taken"));
                story.say("Noah picks seat A1: " + (shop.hold("A1", "Noah", 60_000) ? "held for him" : "sorry, taken"));
                shop.hold("A2", "Noah", 300);
                story.say("Noah picks seat A2, then walks away");
                Thread.sleep(600);
                story.say("his time runs out, Zoe picks A2: " + (shop.hold("A2", "Zoe", 60_000) ? "held for her" : "taken"));

                story.moment("PAYING FOR THE SEAT");
                story.say("Noah tries to pay for A2: " + (shop.pay("A2", "Noah") ? "SOLD" : "too late, no longer his"));
                story.say("Zoe pays for A2: " + (shop.pay("A2", "Zoe") ? "SOLD" : "refused"));
                story.say("seat A2 belongs to " + shop.ownerOf("A2"));

                story.moment("SOMEONE CLICKS TOO FAST");
                int allowed = 0;
                for (int i = 0; i < 50; i++) {
                    allowed += shop.mayClick("robot", 5) ? 1 : 0;
                }
                story.say("a robot clicks 50 times, clicks answered: " + allowed);
                story.say("Emma clicks once: " + (shop.mayClick("Emma", 5) ? "answered" : "refused"));

                story.moment("SPEAKING REDIS");
                story.say("SET greeting hello  -> " + valkey.set("greeting", "hello"));
                story.say("GET greeting        -> " + valkey.get("greeting"));
                boolean valkeyItself = new String((byte[]) valkey.sendCommand(Protocol.Command.INFO, "server"))
                        .contains("server_name:valkey");
                story.say("the same words as Redis, answered by Valkey: " + valkeyItself);
            }
        }
        return story.text();
    }
}
