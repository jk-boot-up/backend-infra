package com.jk.explore.infra.opentelemetry;

import com.fasterxml.jackson.databind.JsonNode;
import io.opentelemetry.api.common.AttributeKey;
import io.opentelemetry.api.common.Attributes;
import io.opentelemetry.api.logs.Logger;
import io.opentelemetry.api.logs.Severity;
import io.opentelemetry.api.metrics.LongCounter;
import io.opentelemetry.api.trace.Span;
import io.opentelemetry.api.trace.Tracer;
import io.opentelemetry.context.Scope;
import io.opentelemetry.exporter.otlp.http.logs.OtlpHttpLogRecordExporter;
import io.opentelemetry.exporter.otlp.http.metrics.OtlpHttpMetricExporter;
import io.opentelemetry.exporter.otlp.http.trace.OtlpHttpSpanExporter;
import io.opentelemetry.sdk.OpenTelemetrySdk;
import io.opentelemetry.sdk.logs.SdkLoggerProvider;
import io.opentelemetry.sdk.logs.export.BatchLogRecordProcessor;
import io.opentelemetry.sdk.metrics.SdkMeterProvider;
import io.opentelemetry.sdk.metrics.export.PeriodicMetricReader;
import io.opentelemetry.sdk.resources.Resource;
import io.opentelemetry.sdk.trace.SdkTracerProvider;
import io.opentelemetry.sdk.trace.export.BatchSpanProcessor;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.TreeSet;
import java.util.concurrent.TimeUnit;
import java.util.stream.StreamSupport;
import org.testcontainers.Testcontainers;
import org.testcontainers.containers.wait.strategy.Wait;
import org.testcontainers.images.builder.Transferable;

/** A small clinic that wants to know how its program is doing, and keeps its patients' names to itself. */
public final class SmallClinic {

    static final String IMAGE = "otel/opentelemetry-collector-contrib:0.167.0";

    private SmallClinic() {
    }

    public static void main(String[] args) throws Exception {
        System.out.print(run());
    }

    public static String run() throws Exception {
        Story story = new Story();
        try (Listener clinic = new Listener(); Listener helpers = new Listener()) {
            Testcontainers.exposeHostPorts(clinic.port(), helpers.port());
            String rules = read().replace("@CLINIC@", "" + clinic.port()).replace("@HELPERS@", "" + helpers.port());
            try (var collector = Servers.local(IMAGE, 128, 4318, 13133).withAccessToHost(true)
                    .withCopyToContainer(Transferable.of(rules), "/etc/otelcol-contrib/config.yaml")
                    .waitingFor(Wait.forHttp("/").forPort(13133))) {
                collector.start();
                try (OpenTelemetrySdk telemetry = telemetry("http://127.0.0.1:" + collector.getMappedPort(4318))) {
                    morning(telemetry);
                }
                Http.waitUntil("all news has arrived", () -> clinic.spans().size() >= 6 && helpers.spans().size() >= 6
                        && !clinic.metrics().isEmpty() && clinic.logs().size() >= 3);
            }
            tell(story, clinic, helpers);
        }
        return story.text();
    }

    /** Three patients come in. The program reports what it does and knows nothing about the listeners. */
    private static void morning(OpenTelemetrySdk telemetry) {
        Tracer tracer = telemetry.getTracer("clinic");
        Logger diary = telemetry.getLogsBridge().get("clinic");
        LongCounter visits = telemetry.getMeter("clinic").counterBuilder("visits").build();
        for (String patient : List.of("Ida", "Jon", "Kim")) {
            Span visit = tracer.spanBuilder("visit").setAttribute("patient.name", patient).setAttribute("patient.phone", "555-0100")
                    .setAttribute("room", "2").startSpan();
            try (Scope ignored = visit.makeCurrent()) {
                Span look = tracer.spanBuilder("look up the file").startSpan();
                look.end();
                diary.logRecordBuilder().setSeverity(Severity.INFO).setBody("a visit in room 2").setAttribute(AttributeKey.stringKey("patient.name"), patient).emit();
                visits.add(1, Attributes.of(AttributeKey.stringKey("room"), "2"));
            } finally {
                visit.end();
            }
        }
        for (int i = 0; i < 100; i++) {
            tracer.spanBuilder("heartbeat").startSpan().end();
        }
    }

    private static void tell(Story story, Listener clinic, Listener helpers) {
        story.moment("ONE PROGRAM, THREE KINDS OF NEWS");
        story.say("three patients come in");
        story.say("steps recorded: " + clinic.spans().size() + ", diary lines: " + clinic.logs().size());
        JsonNode counter = clinic.metrics().getLast();
        story.say("counter \"" + counter.get("name").asText() + "\": " + counter.at("/sum/dataPoints/0/asInt").asText());

        story.moment("THEY BELONG TOGETHER");
        JsonNode line = clinic.logs().getFirst();
        List<String> steps = clinic.spans().stream().filter(s -> s.get("traceId").asText().equals(line.get("traceId").asText()))
                .map(s -> s.get("name").asText()).sorted().toList();
        story.say("the diary says \"" + line.at("/body/stringValue").asText() + "\", the steps of that visit: " + steps);

        story.moment("NO NAMES LEAVE THE BUILDING");
        TreeSet<String> fields = new TreeSet<>();
        clinic.spans().forEach(s -> StreamSupport.stream(s.path("attributes").spliterator(), false).forEach(a -> fields.add(a.get("key").asText())));
        story.say("the program recorded: patient.name, patient.phone, room");
        story.say("the listeners received: " + fields);
        String everything = clinic.spans() + " " + clinic.logs() + " " + clinic.metrics() + " " + helpers.spans();
        story.say("Ida, Jon or Kim appear anywhere: " + (everything.contains("Ida") || everything.contains("Jon") || everything.contains("Kim")));

        story.moment("NOBODY CARES ABOUT THE HEARTBEAT");
        story.say("the program sent 100 heartbeats, received: "
                + clinic.spans().stream().filter(s -> s.get("name").asText().equals("heartbeat")).count());

        story.moment("TWO LISTENERS");
        story.say("the clinic's own screen got " + clinic.spans().size() + " steps, the helpers next door got " + helpers.spans().size());
        story.say("the program only knows one address: the Collector's");
    }

    private static OpenTelemetrySdk telemetry(String collector) {
        Resource name = Resource.getDefault().toBuilder().put("service.name", "appointments").build();
        return OpenTelemetrySdk.builder()
                .setTracerProvider(SdkTracerProvider.builder().setResource(name)
                        .addSpanProcessor(BatchSpanProcessor.builder(OtlpHttpSpanExporter.builder().setEndpoint(collector + "/v1/traces").build()).build()).build())
                .setMeterProvider(SdkMeterProvider.builder().setResource(name)
                        .registerMetricReader(PeriodicMetricReader.builder(OtlpHttpMetricExporter.builder().setEndpoint(collector + "/v1/metrics").build())
                                .setInterval(1, TimeUnit.HOURS).build()).build())
                .setLoggerProvider(SdkLoggerProvider.builder().setResource(name)
                        .addLogRecordProcessor(BatchLogRecordProcessor.builder(OtlpHttpLogRecordExporter.builder().setEndpoint(collector + "/v1/logs").build()).build())
                        .build())
                .build();
    }

    private static String read() throws IOException {
        try (InputStream in = SmallClinic.class.getResourceAsStream("/collector.yaml")) {
            return new String(in.readAllBytes(), StandardCharsets.UTF_8);
        }
    }
}
