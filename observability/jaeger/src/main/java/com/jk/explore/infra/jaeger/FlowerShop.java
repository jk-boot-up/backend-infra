package com.jk.explore.infra.jaeger;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.opentelemetry.api.common.AttributeKey;
import io.opentelemetry.api.common.Attributes;
import io.opentelemetry.api.trace.Span;
import io.opentelemetry.api.trace.StatusCode;
import io.opentelemetry.context.Context;
import io.opentelemetry.exporter.otlp.http.trace.OtlpHttpSpanExporter;
import io.opentelemetry.sdk.resources.Resource;
import io.opentelemetry.sdk.trace.SdkTracerProvider;
import io.opentelemetry.sdk.trace.export.BatchSpanProcessor;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import java.util.stream.StreamSupport;
import org.testcontainers.containers.wait.strategy.Wait;

/** A flower shop that wants to know why some orders take so long. */
public final class FlowerShop implements AutoCloseable {

    static final String IMAGE = "jaegertracing/jaeger:2.23.0";
    private static final ObjectMapper JSON = new ObjectMapper();
    private static final long MORNING = Instant.now().toEpochMilli() - 3_600_000;

    private final String jaeger;
    private final OtlpHttpSpanExporter exporter;
    private final Map<String, SdkTracerProvider> programs = new HashMap<>();
    private final Story story = new Story();

    private FlowerShop(String jaeger, String receiver) {
        this.jaeger = jaeger;
        this.exporter = OtlpHttpSpanExporter.builder().setEndpoint(receiver + "/v1/traces").build();
    }

    public static void main(String[] args) throws Exception {
        System.out.print(run());
    }

    public static String run() throws Exception {
        try (var server = Servers.local(IMAGE, 96, 16686, 4318).waitingFor(Wait.forHttp("/").forPort(16686))) {
            server.start();
            try (FlowerShop shop = new FlowerShop("http://127.0.0.1:" + server.getMappedPort(16686) + "/api/v3",
                    "http://127.0.0.1:" + server.getMappedPort(4318))) {
                shop.day();
                return shop.story.text();
            }
        }
    }

    private void day() throws Exception {
        for (int i = 1; i <= 20; i++) {
            order("roses " + i, i * 1000, 30, false);
        }
        String slow = order("tulips", 30_000, 1900, false);
        String broken = order("lilies", 40_000, 30, true);
        programs.values().forEach(p -> p.forceFlush().join(20, TimeUnit.SECONDS));
        Http.waitUntil("all orders have arrived", () -> traces("").size() == 22);

        story.moment("ONE ORDER, ONE PICTURE");
        story.say("orders recorded: " + traces("").size());
        draw(slow);

        story.moment("WHERE DID THE TIME GO?");
        Step longest = traces("").get(slow).stream().filter(step -> !step.first()).max(Comparator.comparingLong(Step::millis)).orElseThrow();
        story.say("the longest step inside the order: " + longest.name() + ", " + longest.millis() + " milliseconds");

        story.moment("ONLY THE SLOW ONES");
        story.say("orders that took more than a second: " + traces("&query.duration_min=1s").size());

        story.moment("SOMETHING WENT WRONG");
        Map<String, List<Step>> errors = traces("&query.attributes=" + URLEncoder.encode("{\"error\":\"true\"}", StandardCharsets.UTF_8));
        story.say("orders with an error: " + errors.size() + ", it is the lilies: " + errors.containsKey(broken));
        errors.get(broken).stream().filter(step -> !step.trouble().isEmpty()).forEach(step -> story.say(step.name() + ": " + step.trouble()));

        story.moment("WHO TALKS TO WHOM?");
        story.say("programs seen: " + StreamSupport.stream(read("/services").get("services").spliterator(), false).map(JsonNode::asText)
                .filter(programs::containsKey).sorted().toList());
    }

    /** Records one order. Every program notes its own steps, and all of them carry the same trace number. */
    private String order(String flowers, long after, int planning, boolean cardRefused) {
        long at = MORNING + after;
        Span order = step("shop", "order flowers", Context.root(), at);
        order.setAttribute("flowers", flowers);
        Context inside = Context.root().with(order);
        end(step("stock", "find the flowers", inside, at + 5), at + 25);
        Span payment = step("payment", "charge the card", inside, at + 25);
        if (cardRefused) {
            payment.setStatus(StatusCode.ERROR, "the card has expired");
            order.setStatus(StatusCode.ERROR);
            end(payment, at + 65);
            end(order, at + 70);
            return order.getSpanContext().getTraceId();
        }
        end(payment, at + 65);
        Span plan = step("delivery", "plan the delivery", inside, at + 65);
        end(step("delivery", "look at the map", Context.root().with(plan), at + 70), at + 65 + planning - 5);
        end(plan, at + 65 + planning);
        end(order, at + 70 + planning);
        return order.getSpanContext().getTraceId();
    }

    private Span step(String program, String name, Context parent, long at) {
        return programs.computeIfAbsent(program, p -> SdkTracerProvider.builder()
                        .setResource(Resource.create(Attributes.of(AttributeKey.stringKey("service.name"), p)))
                        .addSpanProcessor(BatchSpanProcessor.builder(exporter).build()).build())
                .get("flowers").spanBuilder(name).setParent(parent).setStartTimestamp(at, TimeUnit.MILLISECONDS).startSpan();
    }

    private static void end(Span step, long at) {
        step.end(at, TimeUnit.MILLISECONDS);
    }

    /** Draws the steps of a trace below each other, the way Jaeger's web page does. */
    private void draw(String trace) throws Exception {
        List<Step> steps = traces("").get(trace).stream().sorted(Comparator.comparingLong(Step::from)).toList();
        long start = steps.getFirst().from();
        for (Step step : steps) {
            story.say(String.format("%-8s  %-18s  from %4d to %4d ms", step.program(), step.name(), step.from() - start, step.to() - start));
        }
    }

    /** One step as Jaeger remembers it. Times are in milliseconds; "trouble" is empty when all went well. */
    private record Step(String program, String name, boolean first, long from, long to, String trouble) {
        long millis() {
            return to - from;
        }
    }

    /** All orders that match, as lists of steps, found by their trace number. */
    private Map<String, List<Step>> traces(String filter) throws Exception {
        Map<String, List<Step>> traces = new HashMap<>();
        JsonNode found = read("/traces?query.service_name=shop&query.search_depth=100&query.start_time_min=" + Instant.ofEpochMilli(MORNING - 60_000)
                + "&query.start_time_max=" + Instant.ofEpochMilli(MORNING + 3_600_000) + filter);
        for (JsonNode part : found.at("/result/resourceSpans")) {
            String program = "";
            for (JsonNode attribute : part.at("/resource/attributes")) {
                program = attribute.get("key").asText().equals("service.name") ? attribute.at("/value/stringValue").asText() : program;
            }
            for (JsonNode scope : part.get("scopeSpans")) {
                for (JsonNode span : scope.get("spans")) {
                    traces.computeIfAbsent(span.get("traceId").asText(), t -> new ArrayList<>()).add(new Step(program, span.get("name").asText(),
                            span.path("parentSpanId").asText().isEmpty(), span.get("startTimeUnixNano").asLong() / 1_000_000,
                            span.get("endTimeUnixNano").asLong() / 1_000_000, span.at("/status/message").asText()));
                }
            }
        }
        return traces;
    }

    private JsonNode read(String path) throws Exception {
        return JSON.readTree(Http.get(jaeger + path).body());
    }

    @Override
    public void close() {
        programs.values().forEach(SdkTracerProvider::close);
    }
}
