package com.jk.explore.infra.loki;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import org.testcontainers.containers.wait.strategy.Wait;

/** A night train, and the diaries its computers write. */
public final class NightTrain {

    static final String IMAGE = "grafana/loki:3.7.11";
    private static final ObjectMapper JSON = new ObjectMapper();

    private final String loki;
    /** The night began two hours ago. Loki does not look for fresh lines that are more than three hours old. */
    private final long night = Instant.now().getEpochSecond() - 2 * 3600;
    private final Story story = new Story();

    private NightTrain(String loki) {
        this.loki = loki;
    }

    public static void main(String[] args) throws Exception {
        System.out.print(run());
    }

    public static String run() throws Exception {
        try (var server = Servers.local(IMAGE, 192, 3100)
                // Loki refuses new lines when the disk is 90 percent full. For this small story that does not matter.
                .withCommand("-config.file=/etc/loki/local-config.yaml", "-reporting.enabled=false", "-ingester.wal-disk-full-threshold=0")
                .waitingFor(Wait.forHttp("/ready").forPort(3100))) {
            server.start();
            NightTrain train = new NightTrain("http://127.0.0.1:" + server.getMappedPort(3100) + "/loki/api/v1");
            train.night();
            return train.story.text();
        }
    }

    private void night() throws Exception {
        story.moment("ALL DIARIES IN ONE PLACE");
        List<String> heating = new ArrayList<>();
        for (int coach = 1; coach <= 10; coach++) {
            for (int hour = 0; hour < 5; hour++) {
                int degrees = coach == 7 && hour >= 2 ? 12 : 20;
                heating.add("{\"level\":\"%s\",\"coach\":%d,\"degrees\":%d,\"message\":\"%s\"}"
                        .formatted(degrees < 15 ? "warn" : "info", coach, degrees, degrees < 15 ? "too cold" : "all good"));
            }
        }
        write("heating", heating);
        write("doors", List.of("{\"level\":\"info\",\"message\":\"doors closed\"}", "{\"level\":\"error\",\"coach\":7,\"message\":\"window does not close\"}"));
        write("bell", List.of("{\"level\":\"info\",\"call\":\"c-81\",\"message\":\"passenger rings, coach 7\"}"));
        write("kitchen", List.of("{\"level\":\"info\",\"call\":\"c-80\",\"message\":\"one coffee\"}", "{\"level\":\"info\",\"call\":\"c-81\",\"message\":\"hot tea for coach 7\"}"));
        write("staff", List.of("{\"level\":\"info\",\"call\":\"c-81\",\"message\":\"tea and a blanket delivered\"}"));
        Http.waitUntil("all lines can be found", () -> number("sum(count_over_time({train=\"night\"}[12h]))").equals("56"));
        story.say("lines written by 5 computers: " + number("sum(count_over_time({train=\"night\"}[12h]))"));

        story.moment("ONE COMPUTER'S DIARY");
        lines("{program=\"doors\"}").forEach(line -> story.say("doors: " + line));

        story.moment("LOOKING FOR A WORD");
        story.say("lines with \"window\" in all diaries: " + lines("{train=\"night\"} |= \"window\"").size());

        story.moment("THE COLD COACH");
        story.say("warnings from the heating: " + lines("{program=\"heating\"} | json | level=\"warn\"").size());
        story.say("coaches colder than 15 degrees: "
                + numbers("sum by (coach) (count_over_time({program=\"heating\"} | json | degrees < 15 [12h]))", "coach"));

        story.moment("COUNTING INSTEAD OF READING");
        story.say("lines for each program: " + numbers("sum by (program) (count_over_time({train=\"night\"}[12h]))", "program"));

        story.moment("FOLLOWING ONE PASSENGER'S CALL");
        lines("{train=\"night\"} |= \"c-81\"").forEach(line -> story.say("call c-81: " + line));
        story.say("the window was open, the coach got cold, and the staff was kind");
    }

    private int written;

    private void write(String program, List<String> lines) throws Exception {
        ObjectNode request = JSON.createObjectNode();
        ObjectNode stream = request.putArray("streams").addObject();
        stream.putObject("stream").put("train", "night").put("program", program);
        ArrayNode values = stream.putArray("values");
        for (String line : lines) {
            values.addArray().add((night + written++ * 60L) + "000000000").add(line);
        }
        var answer = Http.send("POST", loki + "/push", request.toString(), "Content-Type", "application/json");
        if (answer.statusCode() != 204) {
            throw new IllegalStateException(answer.body());
        }
    }

    /** The messages that match, in the order they were written. */
    private List<String> lines(String question) throws Exception {
        TreeMap<String, String> found = new TreeMap<>();
        for (JsonNode stream : ask("/query_range?direction=forward&limit=500&start=" + (night - 60) + "&end=" + (night + 2 * 3600) + "&query=", question)) {
            for (JsonNode value : stream.get("values")) {
                found.put(value.get(0).asText(), JSON.readTree(value.get(1).asText()).get("message").asText());
            }
        }
        return List.copyOf(found.values());
    }

    private String number(String question) throws Exception {
        JsonNode result = ask("/query?query=", question);
        return result.isEmpty() ? "0" : result.get(0).get("value").get(1).asText();
    }

    private Map<String, String> numbers(String question, String label) throws Exception {
        Map<String, String> numbers = new TreeMap<>();
        ask("/query?query=", question).forEach(r -> numbers.put(r.at("/metric/" + label).asText(), r.get("value").get(1).asText()));
        return numbers;
    }

    private JsonNode ask(String path, String question) throws Exception {
        var answer = Http.get(loki + path + URLEncoder.encode(question, StandardCharsets.UTF_8));
        if (answer.statusCode() != 200) {
            throw new IllegalStateException(answer.body());
        }
        return JSON.readTree(answer.body()).at("/data/result");
    }
}
