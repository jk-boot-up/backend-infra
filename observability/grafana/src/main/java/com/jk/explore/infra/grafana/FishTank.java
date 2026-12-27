package com.jk.explore.infra.grafana;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.UUID;
import org.testcontainers.containers.GenericContainer;
import org.testcontainers.containers.wait.strategy.Wait;
import org.testcontainers.images.builder.Transferable;

/** The screen in the hall of a big aquarium. */
public final class FishTank {

    static final String IMAGE = "grafana/grafana:13.4.1-slim";
    private static final ObjectMapper JSON = new ObjectMapper();

    private final String grafana;
    private final String keeper;
    private final Story story = new Story();

    private FishTank(String grafana, String password) {
        this.grafana = grafana;
        this.keeper = "Basic " + Base64.getEncoder().encodeToString(("admin:" + password).getBytes(StandardCharsets.UTF_8));
    }

    public static void main(String[] args) throws Exception {
        System.out.print(run());
    }

    public static String run() throws Exception {
        String password = UUID.randomUUID().toString();
        GenericContainer<?> server = Servers.local(IMAGE, 320, 3000)
                .withEnv("GF_SECURITY_ADMIN_PASSWORD", password)
                .withEnv("GF_AUTH_ANONYMOUS_ENABLED", "true").withEnv("GF_AUTH_ANONYMOUS_ORG_ROLE", "Viewer")
                .withEnv("GF_ANALYTICS_REPORTING_ENABLED", "false").withEnv("GF_ANALYTICS_CHECK_FOR_UPDATES", "false")
                .withEnv("GF_PLUGINS_PREINSTALL_DISABLED", "true")
                .waitingFor(Wait.forHttp("/api/health").forPort(3000));
        for (String file : new String[] {"datasources/water.yaml", "dashboards/files.yaml", "dashboards/tank.json", "alerting/rules.yaml"}) {
            server.withCopyToContainer(Transferable.of(read(file)), "/etc/grafana/provisioning/" + file);
        }
        try (server) {
            server.start();
            FishTank tank = new FishTank("http://127.0.0.1:" + server.getMappedPort(3000) + "/api", password);
            tank.day();
            return tank.story.text();
        }
    }

    private void day() throws Exception {
        story.moment("THE SCREEN IS ALREADY THERE");
        Http.waitUntil("the screen is loaded", () -> Http.get(grafana + "/dashboards/uid/tank").statusCode() == 200);
        JsonNode screen = JSON.readTree(Http.get(grafana + "/dashboards/uid/tank").body());
        story.say("nobody clicked anything, on the wall: " + screen.at("/dashboard/title").asText());
        story.say("it came from the file: " + screen.at("/meta/provisionedExternalId").asText());

        story.moment("WHAT THE SCREEN SHOWS");
        JsonNode panel = screen.at("/dashboard/panels/0");
        ObjectNode question = JSON.createObjectNode().put("from", "now-1h").put("to", "now");
        ObjectNode target = panel.at("/targets/0").deepCopy();
        target.set("datasource", panel.get("datasource"));
        question.putArray("queries").add(target);
        JsonNode columns = JSON.readTree(Http.send("POST", grafana + "/ds/query", question.toString(), "Content-Type", "application/json").body())
                .at("/results/A/frames/0/data/values");
        story.say("panel \"" + panel.get("title").asText() + "\"");
        for (int i = 0; i < columns.get(0).size(); i++) {
            story.say(columns.get(0).get(i).asText() + " o'clock: " + columns.get(1).get(i).asText());
        }

        story.moment("LOOK, BUT DO NOT TOUCH");
        story.say("a visitor looks at the screen: " + Http.get(grafana + "/dashboards/uid/tank").statusCode());
        story.say("a visitor hangs up a new one: " + save("Fish jokes", null, null).statusCode());
        var saved = save("Feeding times", null, keeper);
        story.say("a keeper hangs up a new one: " + saved.statusCode());

        story.moment("WHO MOVED THE PICTURE?");
        String uid = JSON.readTree(saved.body()).get("uid").asText();
        save("Feeding tmies", uid, keeper);
        story.say("a keeper is in a hurry and saves: " + title(uid));
        Http.send("POST", grafana + "/dashboards/uid/" + uid + "/restore", "{\"version\": 1}", "Authorization", keeper, "Content-Type", "application/json");
        story.say("version 1 is brought back: " + title(uid));

        story.moment("NOBODY HAS TO STARE");
        Http.waitUntil("the alarm rings", () -> alarm().equals("firing"));
        story.say("the rule: more than 29 degrees, the water: 31, the alarm: " + alarm());
    }

    private String alarm() throws Exception {
        JsonNode group = JSON.readTree(Http.get(grafana + "/prometheus/grafana/api/v1/rules", "Authorization", keeper).body()).at("/data/groups/0");
        return group.at("/rules/0/state").asText();
    }

    private String title(String uid) throws Exception {
        return JSON.readTree(Http.get(grafana + "/dashboards/uid/" + uid, "Authorization", keeper).body()).at("/dashboard/title").asText();
    }

    private java.net.http.HttpResponse<String> save(String title, String uid, String who) throws Exception {
        ObjectNode request = JSON.createObjectNode().put("overwrite", true);
        ObjectNode screen = request.putObject("dashboard").put("title", title);
        if (uid != null) {
            screen.put("uid", uid);
        }
        return who == null ? Http.send("POST", grafana + "/dashboards/db", request.toString(), "Content-Type", "application/json")
                : Http.send("POST", grafana + "/dashboards/db", request.toString(), "Content-Type", "application/json", "Authorization", who);
    }

    private static String read(String file) throws IOException {
        try (InputStream in = FishTank.class.getResourceAsStream("/provisioning/" + file)) {
            return new String(in.readAllBytes(), StandardCharsets.UTF_8);
        }
    }
}
