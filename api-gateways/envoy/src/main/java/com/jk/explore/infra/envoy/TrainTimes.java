package com.jk.explore.infra.envoy;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.TreeMap;
import org.testcontainers.Testcontainers;
import org.testcontainers.containers.wait.strategy.Wait;
import org.testcontainers.images.builder.Transferable;

/** An app for train times, and the careful messenger behind it. */
public final class TrainTimes {

    static final String IMAGE = "envoyproxy/envoy:v1.40.2";

    private TrainTimes() {
    }

    public static void main(String[] args) throws Exception {
        System.out.print(run());
    }

    public static String run() throws Exception {
        Story story = new Story();
        try (Backend oldVersion = new Backend("old version"); Backend newVersion = new Backend("new version");
                Backend table = new Backend("next train 9:15"); Backend north = new Backend("north"); Backend south = new Backend("south")) {
            Testcontainers.exposeHostPorts(oldVersion.port(), newVersion.port(), table.port(), north.port(), south.port());
            String settings = read().replace("@OLD@", "" + oldVersion.port()).replace("@NEW@", "" + newVersion.port())
                    .replace("@TABLE@", "" + table.port()).replace("@NORTH@", "" + north.port()).replace("@SOUTH@", "" + south.port());
            try (var envoy = Servers.local(IMAGE, 128, 8080, 9901).withAccessToHost(true)
                    .withCopyToContainer(Transferable.of(settings), "/etc/envoy/envoy.yaml")
                    .waitingFor(Wait.forHttp("/ready").forPort(9901))) {
                envoy.start();
                day(story, "http://127.0.0.1:" + envoy.getMappedPort(8080), "http://127.0.0.1:" + envoy.getMappedPort(9901), table, north, south);
            }
        }
        return story.text();
    }

    private static void day(Story story, String app, String counters, Backend table, Backend north, Backend south) throws Exception {
        story.moment("ONE IN TEN");
        Map<String, Integer> seen = new TreeMap<>();
        for (int i = 0; i < 1000; i++) {
            seen.merge(Http.get(app + "/times").body(), 1, Integer::sum);
        }
        int fresh = seen.get("new version");
        story.say("1000 travellers, between 50 and 150 of them see the new version: " + (fresh >= 50 && fresh <= 150));

        story.moment("THE TESTERS");
        int right = 0;
        for (int i = 0; i < 20; i++) {
            right += Http.get(app + "/times", "x-tester", "yes").body().equals("new version") ? 1 : 0;
        }
        story.say("the team looks 20 times and sees the new version: " + right + " times");

        story.moment("IT STUMBLES");
        table.failNext(2);
        var answer = Http.get(app + "/timetable");
        story.say("the timetable computer fails twice, the traveller reads: " + answer.body());
        story.say("requests it really got: " + table.calls());

        story.moment("IT FALLS ASLEEP");
        table.beSlow(5000);
        long start = System.nanoTime();
        int status = Http.get(app + "/timetable").statusCode();
        long millis = (System.nanoTime() - start) / 1_000_000;
        story.say("it would take 5 seconds, Envoy gives up after about one: " + status + ", waited less than 2 seconds: " + (millis < 2000));

        story.moment("IT IS REALLY ILL");
        north.answerWith(500);
        int errors = 0;
        for (int i = 0; i < 100 && errors < 3; i++) {
            errors += Http.get(app + "/platforms").statusCode() == 500 ? 1 : 0;
        }
        Http.waitUntil("the ill server is left out", () -> count(counters, "cluster.platforms.outlier_detection.ejections_active") == 1);
        int good = 0;
        for (int i = 0; i < 20; i++) {
            good += Http.get(app + "/platforms").body().equals("south") ? 1 : 0;
        }
        story.say("one of two servers fails " + errors + " times and is left out for a minute");
        story.say("the next 20 travellers get a good answer: " + good);

        story.moment("WHAT HAPPENED?");
        story.say("requests tried again: " + (count(counters, "cluster.timetable.upstream_rq_retry") >= 2)
                + ", time limits reached: " + count(counters, "cluster.timetable.upstream_rq_timeout"));
    }

    private static int count(String counters, String name) throws Exception {
        String line = Http.get(counters + "/stats?filter=%5E" + name + "%24").body().strip();
        return line.isEmpty() ? 0 : Integer.parseInt(line.substring(line.lastIndexOf(' ') + 1));
    }

    private static String read() throws IOException {
        try (InputStream in = TrainTimes.class.getResourceAsStream("/envoy.yaml")) {
            return new String(in.readAllBytes(), StandardCharsets.UTF_8);
        }
    }
}
