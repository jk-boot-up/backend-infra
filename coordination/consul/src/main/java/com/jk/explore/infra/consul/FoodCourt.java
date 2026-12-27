package com.jk.explore.infra.consul;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;
import java.util.stream.StreamSupport;
import org.testcontainers.Testcontainers;
import org.testcontainers.containers.wait.strategy.Wait;

/** A food court where kitchens come and go. */
public final class FoodCourt {

    static final String IMAGE = "hashicorp/consul:2.1.1";
    private static final ObjectMapper JSON = new ObjectMapper();

    private final String board;
    private final Story story = new Story();

    private FoodCourt(String board) {
        this.board = board;
    }

    public static void main(String[] args) throws Exception {
        System.out.print(run());
    }

    public static String run() throws Exception {
        try (Backend roma = new Backend("Roma"); Backend napoli = new Backend("Napoli")) {
            Testcontainers.exposeHostPorts(roma.port(), napoli.port());
            try (var consul = Servers.local(IMAGE, 128, 8500).withAccessToHost(true)
                    .withCommand("agent", "-dev", "-client", "0.0.0.0", "-disable-host-node-id")
                    .waitingFor(Wait.forHttp("/v1/status/leader").forPort(8500).forResponsePredicate(leader -> leader.contains(":")))) {
                consul.start();
                FoodCourt court = new FoodCourt("http://127.0.0.1:" + consul.getMappedPort(8500) + "/v1");
                court.day(roma, napoli);
                return court.story.text();
            }
        }
    }

    private void day(Backend roma, Backend napoli) throws Exception {
        story.moment("PUTTING A NAME ON THE BOARD");
        register("Napoli", napoli);
        register("Roma", roma);
        story.say("two kitchens register for: pizza");

        story.moment("\"WHO MAKES PIZZA?\"");
        Http.waitUntil("both kitchens are well", () -> kitchens().size() == 2);
        story.say("the board says: " + kitchens());

        story.moment("THE OVEN BREAKS");
        roma.answerWith(500);
        Http.waitUntil("the ill kitchen is left out", () -> kitchens().size() == 1);
        story.say("Roma's oven breaks, a moment later the board says: " + kitchens());

        story.moment("TELL ME WHEN IT CHANGES");
        String index = Http.get(board + "/health/service/pizza?passing").headers().firstValue("X-Consul-Index").orElseThrow();
        CompletableFuture<JsonNode> news = CompletableFuture.supplyAsync(() -> {
            try {
                return read("/health/service/pizza?passing&wait=25s&index=" + index);
            } catch (Exception e) {
                throw new IllegalStateException(e);
            }
        });
        Thread.sleep(300);
        story.say("a waiter asks and waits, answered already: " + news.isDone());
        roma.answerWith(200);
        story.say("Roma cooks again, the waiter is told: " + names(news.get(30, TimeUnit.SECONDS)));

        story.moment("THE DISH OF THE DAY");
        Http.send("PUT", board + "/kv/court/dish", "soup");
        JsonNode dish = read("/kv/court/dish").get(0);
        story.say("the board says: " + text(dish));
        long seen = dish.get("ModifyIndex").asLong();
        story.say("the chef changes it to salad: " + changed(seen, "salad"));
        story.say("the owner still saw soup and writes pasta: " + changed(seen, "pasta"));
        story.say("the board says: " + text(read("/kv/court/dish").get(0)));

        story.moment("ONE KEY FOR THE CELLAR");
        String cook = session("cook");
        String cleaner = session("cleaner");
        story.say("the cook takes the key: " + Http.send("PUT", board + "/kv/cellar?acquire=" + cook, "cook").body().strip());
        story.say("the cleaner takes the key: " + Http.send("PUT", board + "/kv/cellar?acquire=" + cleaner, "cleaner").body().strip());
        Http.send("PUT", board + "/kv/cellar?release=" + cook, "");
        story.say("the cook brings it back, the cleaner tries again: "
                + Http.send("PUT", board + "/kv/cellar?acquire=" + cleaner, "cleaner").body().strip());
    }

    private void register(String name, Backend kitchen) throws Exception {
        var answer = Http.send("PUT", board + "/agent/service/register", """
                {"ID": "%s", "Name": "pizza", "Address": "127.0.0.1", "Port": %d,
                 "Check": {"HTTP": "http://host.testcontainers.internal:%d/health", "Interval": "1s", "Timeout": "2s"}}
                """.formatted(name, kitchen.port(), kitchen.port()));
        if (answer.statusCode() != 200) {
            throw new IllegalStateException(answer.body());
        }
    }

    private List<String> kitchens() throws Exception {
        return names(read("/health/service/pizza?passing"));
    }

    private static List<String> names(JsonNode services) {
        return StreamSupport.stream(services.spliterator(), false).map(s -> s.get("Service").get("ID").asText()).sorted().toList();
    }

    /** Writes only if nobody has changed the line since it was read. */
    private String changed(long seen, String dish) throws Exception {
        return Http.send("PUT", board + "/kv/court/dish?cas=" + seen, dish).body().strip().equals("true") ? "DONE" : "REFUSED, it has changed since";
    }

    private String session(String name) throws Exception {
        return JSON.readTree(Http.send("PUT", board + "/session/create", "{\"Name\": \"" + name + "\", \"LockDelay\": \"0s\"}").body()).get("ID").asText();
    }

    private static String text(JsonNode line) {
        return new String(java.util.Base64.getDecoder().decode(line.get("Value").asText()), java.nio.charset.StandardCharsets.UTF_8);
    }

    private JsonNode read(String path) throws Exception {
        return JSON.readTree(Http.get(board + path).body());
    }
}
