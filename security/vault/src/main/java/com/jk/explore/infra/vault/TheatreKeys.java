package com.jk.explore.infra.vault;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Base64;
import java.util.UUID;
import org.testcontainers.Testcontainers;
import org.testcontainers.containers.GenericContainer;
import org.testcontainers.containers.wait.strategy.Wait;

/** The key keeper of a theatre. */
public final class TheatreKeys {

    static final String IMAGE = "hashicorp/vault:2.2.3";
    static final String DATABASE = "postgres:18.6-alpine";
    private static final ObjectMapper JSON = new ObjectMapper();

    private final String vault;
    private final String keeper;
    private final String database;
    private final GenericContainer<?> server;
    private final Story story = new Story();

    private TheatreKeys(GenericContainer<?> server, String keeper, String database) {
        this.server = server;
        this.vault = "http://127.0.0.1:" + server.getMappedPort(8200) + "/v1/";
        this.keeper = keeper;
        this.database = database;
    }

    public static void main(String[] args) throws Exception {
        System.out.print(run());
    }

    public static String run() throws Exception {
        String keeper = UUID.randomUUID().toString();
        String owner = UUID.randomUUID().toString();
        try (var tickets = Servers.local(DATABASE, 96, 5432).withEnv("POSTGRES_PASSWORD", owner)) {
            tickets.start();
            int port = tickets.getMappedPort(5432);
            Testcontainers.exposeHostPorts(port);
            try (var server = Servers.local(IMAGE, 200, 8200).withAccessToHost(true)
                    .withEnv("VAULT_DEV_ROOT_TOKEN_ID", keeper).withEnv("VAULT_DEV_LISTEN_ADDRESS", "0.0.0.0:8200")
                    .withEnv("SKIP_SETCAP", "true")
                    .waitingFor(Wait.forHttp("/v1/sys/health").forPort(8200))) {
                server.start();
                TheatreKeys theatre = new TheatreKeys(server, keeper, "jdbc:postgresql://127.0.0.1:" + port + "/postgres");
                theatre.day(port, owner);
                return theatre.story.text();
            }
        }
    }

    private void day(int databasePort, String owner) throws Exception {
        keeper("PUT", "sys/audit/notebook", object("type", "file").set("options", object("file_path", "/tmp/notebook.log")));

        story.moment("THE KEY CUPBOARD");
        keeper("POST", "secret/data/stage/lights", JSON.createObjectNode().set("data", object("code", "first-code")));
        keeper("POST", "secret/data/stage/lights", JSON.createObjectNode().set("data", object("code", "second-code")));
        story.say("the code for the lights: " + keeper("GET", "secret/data/stage/lights", null).at("/data/data/code").asText());
        story.say("the one before it: " + keeper("GET", "secret/data/stage/lights?version=1", null).at("/data/data/code").asText());

        story.moment("ONLY YOUR OWN DOOR");
        keeper("PUT", "sys/policies/acl/stage-helper", object("policy", "path \"secret/data/stage/*\" { capabilities = [\"read\"] }"));
        keeper("POST", "secret/data/office/safe", JSON.createObjectNode().set("data", object("code", "not-for-helpers")));
        String helper = keeper("POST", "auth/token/create", (ObjectNode) object("ttl", "10m").set("policies", JSON.createArrayNode().add("stage-helper")))
                .at("/auth/client_token").asText();
        story.say("a helper opens stage/lights: " + status("GET", "secret/data/stage/lights", helper));
        story.say("a helper opens office/safe: " + status("GET", "secret/data/office/safe", helper));

        melting(databasePort, owner);
        envelope();
        writing();

        story.moment("THE KEEPER'S NOTEBOOK");
        String notebook = server.execInContainer("cat", "/tmp/notebook.log").getStdout();
        boolean asked = notebook.lines().anyMatch(l -> l.contains("office/safe") && l.contains("permission denied"));
        story.say("the helper at the office safe was written down: " + asked);
        story.say("the codes themselves are in the notebook: " + (notebook.contains("second-code") || notebook.contains("not-for-helpers")));
    }

    private void melting(int databasePort, String owner) throws Exception {
        story.moment("A KEY THAT MELTS");
        keeper("POST", "sys/mounts/database", object("type", "database"));
        keeper("POST", "database/config/tickets", object("plugin_name", "postgresql-database-plugin").put("allowed_roles", "box-office")
                .put("connection_url", "postgresql://{{username}}:{{password}}@host.testcontainers.internal:" + databasePort + "/postgres?sslmode=disable")
                .put("username", "postgres").put("password", owner));
        keeper("POST", "database/roles/box-office", object("db_name", "tickets").put("default_ttl", "10m").put("max_ttl", "1h")
                .put("creation_statements", "CREATE ROLE \"{{name}}\" WITH LOGIN PASSWORD '{{password}}' VALID UNTIL '{{expiration}}'"));
        JsonNode first = keeper("GET", "database/creds/box-office", null);
        JsonNode second = keeper("GET", "database/creds/box-office", null);
        story.say("two helpers ask for the ticket database and get different names: " + !name(first).equals(name(second)));
        story.say("each key melts after minutes: " + first.get("lease_duration").asInt() / 60);
        story.say("the first helper gets in: " + getsIn(first));

        story.moment("TAKE IT BACK");
        keeper("PUT", "sys/leases/revoke", object("lease_id", first.get("lease_id").asText()).put("sync", true));
        story.say("the first key is lost and ended at once, it still opens: " + getsIn(first));
        story.say("the second helper does not notice, that key opens: " + getsIn(second));
    }

    private void envelope() throws Exception {
        story.moment("THE SEALED ENVELOPE");
        String envelope = JSON.readTree(Http.get(vault + "secret/data/stage/lights", "X-Vault-Token", keeper, "X-Vault-Wrap-TTL", "60s").body())
                .at("/wrap_info/token").asText();
        var opened = Http.send("POST", vault + "sys/wrapping/unwrap", "", "X-Vault-Token", envelope);
        story.say("the envelope is opened, inside: " + JSON.readTree(opened.body()).at("/data/data/code").asText());
        story.say("somebody opens it a second time: " + Http.send("POST", vault + "sys/wrapping/unwrap", "", "X-Vault-Token", envelope).statusCode());
    }

    private void writing() throws Exception {
        story.moment("THE SECRET WRITING");
        keeper("POST", "sys/mounts/transit", object("type", "transit"));
        keeper("POST", "transit/keys/letters", JSON.createObjectNode());
        String letter = Base64.getEncoder().encodeToString("the villain is the butler".getBytes(StandardCharsets.UTF_8));
        String hidden = keeper("POST", "transit/encrypt/letters", object("plaintext", letter)).at("/data/ciphertext").asText();
        story.say("the end of the play, encrypted: " + hidden.substring(0, 9) + "...");
        keeper("POST", "transit/keys/letters/rotate", JSON.createObjectNode());
        String renewed = keeper("POST", "transit/rewrap/letters", object("ciphertext", hidden)).at("/data/ciphertext").asText();
        story.say("the key is changed, the text is renewed without showing it: " + renewed.substring(0, 9) + "...");
        String read = keeper("POST", "transit/decrypt/letters", object("ciphertext", renewed)).at("/data/plaintext").asText();
        story.say("and can still be read: " + new String(Base64.getDecoder().decode(read), StandardCharsets.UTF_8));
    }

    private boolean getsIn(JsonNode key) {
        try (Connection connection = DriverManager.getConnection(database, name(key), key.at("/data/password").asText())) {
            return connection.isValid(5);
        } catch (SQLException e) {
            return false;
        }
    }

    private static String name(JsonNode key) {
        return key.at("/data/username").asText();
    }

    private int status(String method, String path, String token) throws Exception {
        return Http.send(method, vault + path, "", "X-Vault-Token", token).statusCode();
    }

    /** A request by the key keeper. Anything but success stops the story. */
    private JsonNode keeper(String method, String path, JsonNode body) throws Exception {
        var answer = Http.send(method, vault + path, body == null ? "" : body.toString(), "X-Vault-Token", keeper);
        if (answer.statusCode() >= 300) {
            throw new IllegalStateException(path + ": " + answer.statusCode() + " " + answer.body());
        }
        return answer.body().isEmpty() ? JSON.createObjectNode() : JSON.readTree(answer.body());
    }

    private static ObjectNode object(String key, String value) {
        return JSON.createObjectNode().put(key, value);
    }
}
