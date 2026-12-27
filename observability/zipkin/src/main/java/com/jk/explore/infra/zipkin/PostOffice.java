package com.jk.explore.infra.zipkin;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.List;
import java.util.TreeSet;
import java.util.stream.StreamSupport;
import org.testcontainers.containers.wait.strategy.Wait;
import zipkin2.reporter.BytesMessageSender;
import zipkin2.reporter.brave.AsyncZipkinSpanHandler;
import zipkin2.reporter.urlconnection.URLConnectionSender;

/** A post office that knows where every parcel has been. */
public final class PostOffice {

    static final String IMAGE = "openzipkin/zipkin:3.6.1";
    private static final ObjectMapper JSON = new ObjectMapper();

    private PostOffice() {
    }

    public static void main(String[] args) throws Exception {
        System.out.print(run());
    }

    public static String run() throws Exception {
        Story story = new Story();
        try (var server = Servers.local(IMAGE, 256, 9411).withEnv("JAVA_OPTS", "-Xmx128m").waitingFor(Wait.forHttp("/health").forPort(9411))) {
            server.start();
            String zipkin = "http://127.0.0.1:" + server.getMappedPort(9411) + "/api/v2";
            try (BytesMessageSender sender = URLConnectionSender.create(zipkin + "/spans");
                    AsyncZipkinSpanHandler stamps = AsyncZipkinSpanHandler.create(sender);
                    Place van = new Place("van", null, stamps);
                    Place hall = new Place("sorting-hall", van, stamps);
                    Place counter = new Place("counter", hall, stamps)) {
                day(story, zipkin, stamps, counter, hall, van);
            }
        }
        return story.text();
    }

    private static void day(Story story, String zipkin, AsyncZipkinSpanHandler stamps, Place counter, Place hall, Place van) throws Exception {
        story.moment("THE SAME NUMBER EVERYWHERE");
        String parcel = Http.get(counter.address().toString()).body();
        story.say("the counter gives the parcel a number");
        story.say("the sorting hall sees the same number: " + parcel.equals(hall.lastNumber()));
        story.say("the van sees the same number: " + parcel.equals(van.lastNumber()));

        story.moment("THE PARCEL'S JOURNEY");
        stamps.flush();
        Http.waitUntil("the journey is complete", () -> places(read(zipkin, "/trace/" + parcel)).size() == 3);
        JsonNode journey = read(zipkin, "/trace/" + parcel);
        story.say("stamps: " + journey.size() + ", places: " + places(journey));
        long starts = StreamSupport.stream(journey.spliterator(), false).filter(s -> !s.has("parentId")).count();
        story.say("journeys that begin somewhere: " + starts);

        story.moment("ONE IN TEN");
        for (int i = 0; i < 50; i++) {
            Http.get(counter.address().toString(), "X-B3-Sampled", i % 10 == 0 ? "1" : "0");
        }
        stamps.flush();
        Http.waitUntil("the recorded parcels are there", () -> read(zipkin, "/traces?limit=100").size() == 6);
        story.say("50 more parcels, the counter marks every tenth, journeys recorded: " + (read(zipkin, "/traces?limit=100").size() - 1));

        story.moment("THE VAN BREAKS DOWN");
        van.breakDown();
        story.say("the customer at the counter gets: " + Http.get(counter.address().toString()).statusCode());
        stamps.flush();
        Http.waitUntil("the failed journey is there", () -> read(zipkin, "/traces?annotationQuery=error").size() == 1);
        for (JsonNode stamp : read(zipkin, "/traces?annotationQuery=error").get(0)) {
            if (stamp.at("/localEndpoint/serviceName").asText().equals("van")) {
                story.say("journeys with an error: 1, the van says: " + stamp.at("/tags/error").asText());
            }
        }

        story.moment("WHO WORKS WITH WHOM?");
        JsonNode links = read(zipkin, "/dependencies?endTs=" + (System.currentTimeMillis() + 60_000) + "&lookback=3600000");
        List<String> map = StreamSupport.stream(links.spliterator(), false).map(l -> l.get("parent").asText() + " -> " + l.get("child").asText()
                + ", " + l.get("callCount").asInt() + " parcels, " + l.path("errorCount").asInt() + " failed").sorted().toList();
        map.forEach(story::say);
    }

    private static TreeSet<String> places(JsonNode journey) {
        TreeSet<String> places = new TreeSet<>();
        journey.forEach(s -> places.add(s.at("/localEndpoint/serviceName").asText()));
        return places;
    }

    private static JsonNode read(String zipkin, String path) throws Exception {
        var answer = Http.get(zipkin + path);
        return answer.statusCode() == 200 ? JSON.readTree(answer.body()) : JSON.createArrayNode();
    }
}
