package com.jk.explore.infra.ceph;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.IOException;
import java.io.InputStream;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.testcontainers.containers.Container.ExecResult;
import org.testcontainers.containers.GenericContainer;
import org.testcontainers.containers.wait.strategy.Wait;
import org.testcontainers.images.builder.Transferable;
import software.amazon.awssdk.auth.credentials.AwsBasicCredentials;
import software.amazon.awssdk.auth.credentials.StaticCredentialsProvider;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.http.urlconnection.UrlConnectionHttpClient;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.s3.S3Client;

/** A seed bank that survives broken storerooms. */
public final class SeedVault {

    static final String IMAGE = "quay.io/ceph/ceph:v21.2.2";
    private static final ObjectMapper JSON = new ObjectMapper();

    private final GenericContainer<?> cluster;
    private final Story story = new Story();

    private SeedVault(GenericContainer<?> cluster) {
        this.cluster = cluster;
    }

    public static void main(String[] args) throws Exception {
        System.out.print(run());
    }

    public static String run() throws Exception {
        String password = UUID.randomUUID().toString();
        try (var cluster = Servers.local(IMAGE, 600, 8000).withTmpFs(Map.of("/ceph", "size=400m")).withEnv("S3_NAME", "gardener").withEnv("S3_PASSWORD", password)
                .withCopyToContainer(Transferable.of(script(), 0755), "/start-ceph.sh")
                .withCreateContainerCmdModifier(c -> c.withEntrypoint("/start-ceph.sh"))
                .waitingFor(Wait.forLogMessage(".*THE SEED VAULT IS OPEN.*", 1).withStartupTimeout(Duration.ofMinutes(3)))) {
            cluster.start();
            SeedVault vault = new SeedVault(cluster);
            vault.year("http://127.0.0.1:" + cluster.getMappedPort(8000), password);
            return vault.story.text();
        }
    }

    private void year(String counter, String password) throws Exception {
        story.moment("THREE STOREROOMS");
        waitFor("all rooms are open", () -> roomsOpen() == 3 && copies("wheat") == 3);
        story.say("storerooms open: " + roomsOpen());
        story.say("copies of every record: " + ask("osd", "pool", "get", "seeds", "size").get("size").asInt());

        story.moment("WHERE IS THE WHEAT?");
        put("wheat", "wheat, 8000 seeds");
        put("rice", "rice, 5000 seeds");
        JsonNode place = ask("osd", "map", "seeds", "wheat");
        JsonNode again = ask("osd", "map", "seeds", "wheat");
        story.say("the name \"wheat\" always leads to the same rooms: " + place.get("acting").equals(again.get("acting")));
        story.say("rooms that hold the wheat: " + place.get("acting").size());

        story.moment("ONE ROOM IS LOCKED");
        lock(0);
        waitFor("the locked room is noticed", () -> roomsOpen() == 2 && copies("wheat") == 2);
        story.say("one of three rooms is locked, copies left: " + copies("wheat"));
        story.say("the wheat can still be read: " + get("wheat"));
        put("maize", "maize, 3000 seeds");
        story.say("and new seeds still come in: " + get("maize"));

        story.moment("THE ROOM IS OPEN AGAIN");
        open(0);
        waitFor("the room has caught up", () -> roomsOpen() == 3 && copies("maize") == 3);
        story.say("the maize came while it was closed, copies now: " + copies("maize"));

        story.moment("TWO ROOMS ARE LOCKED");
        lock(1);
        lock(2);
        waitFor("both locked rooms are noticed", () -> roomsOpen() == 1);
        ExecResult blocked = run("timeout", "5", "rados", "-p", "seeds", "put", "barley", "/etc/hostname");
        story.say("only one copy could be written, so Ceph waits: " + (blocked.getExitCode() == 124));
        open(1);
        open(2);
        waitFor("all rooms are back", () -> roomsOpen() == 3 && copies("wheat") == 3);
        story.say("the rooms are open again, the wheat is there: " + get("wheat"));

        story.moment("THE FRONT COUNTER");
        try (S3Client s3 = S3Client.builder().endpointOverride(URI.create(counter)).region(Region.US_EAST_1).forcePathStyle(true)
                .credentialsProvider(StaticCredentialsProvider.create(AwsBasicCredentials.create("gardener", password)))
                .httpClient(UrlConnectionHttpClient.create()).build()) {
            s3.createBucket(b -> b.bucket("photos"));
            s3.putObject(b -> b.bucket("photos").key("sunflower.txt"), RequestBody.fromString("a photo of a sunflower"));
            List<String> names = s3.listObjectsV2(b -> b.bucket("photos")).contents().stream().map(o -> o.key()).toList();
            story.say("a visitor uses the language of S3: " + names);
            story.say("sunflower.txt: " + s3.getObjectAsBytes(b -> b.bucket("photos").key("sunflower.txt")).asString(StandardCharsets.UTF_8));
        }
    }

    private int roomsOpen() throws Exception {
        return ask("osd", "stat").get("num_up_osds").asInt();
    }

    private int copies(String name) throws Exception {
        int copies = 0;
        for (JsonNode room : ask("osd", "map", "seeds", name).get("acting")) {
            copies += room.asInt() < 1000 && room.asInt() >= 0 ? 1 : 0;
        }
        return copies;
    }

    /** Pauses the program of one storeroom. To the others it looks as if the machine had died. */
    private void lock(int room) throws Exception {
        signal("STOP", room);
    }

    private void open(int room) throws Exception {
        signal("CONT", room);
    }

    private void signal(String signal, int room) throws Exception {
        check(run("pkill", "-" + signal, "-f", "ceph-osd -i " + room + " "));
    }

    private void put(String name, String content) throws Exception {
        check(run("sh", "-c", "printf '%s' \"$1\" | timeout 30 rados -p seeds put \"$0\" -", name, content));
    }

    private String get(String name) throws Exception {
        return check(run("timeout", "30", "rados", "-p", "seeds", "get", name, "-"));
    }

    private JsonNode ask(String... question) throws Exception {
        String[] command = new String[question.length + 3];
        command[0] = "ceph";
        System.arraycopy(question, 0, command, 1, question.length);
        command[question.length + 1] = "--format";
        command[question.length + 2] = "json";
        return JSON.readTree(check(run(command)));
    }

    private ExecResult run(String... command) throws IOException, InterruptedException {
        return cluster.execInContainer(command);
    }

    private static String check(ExecResult result) {
        if (result.getExitCode() != 0) {
            throw new IllegalStateException(result.getStdout() + result.getStderr());
        }
        return result.getStdout();
    }

    private interface Check {
        boolean isTrue() throws Exception;
    }

    private static void waitFor(String what, Check check) throws Exception {
        long end = System.nanoTime() + Duration.ofSeconds(60).toNanos();
        while (!check.isTrue()) {
            if (System.nanoTime() > end) {
                throw new IllegalStateException("Waited a minute, but not true: " + what);
            }
            Thread.sleep(300);
        }
    }

    private static String script() throws IOException {
        try (InputStream in = SeedVault.class.getResourceAsStream("/start-ceph.sh")) {
            return new String(in.readAllBytes(), StandardCharsets.UTF_8);
        }
    }
}
