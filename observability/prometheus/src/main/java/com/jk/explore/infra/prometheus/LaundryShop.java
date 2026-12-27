package com.jk.explore.infra.prometheus;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.prometheus.metrics.core.metrics.Counter;
import io.prometheus.metrics.core.metrics.Gauge;
import io.prometheus.metrics.core.metrics.Histogram;
import io.prometheus.metrics.exporter.httpserver.HTTPServer;
import io.prometheus.metrics.model.registry.PrometheusRegistry;
import java.io.IOException;
import java.io.InputStream;
import java.net.InetAddress;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.stream.StreamSupport;
import org.testcontainers.Testcontainers;
import org.testcontainers.containers.wait.strategy.Wait;
import org.testcontainers.images.builder.Transferable;

/** A laundry shop whose owner sleeps well. */
public final class LaundryShop {

    static final String IMAGE = "prom/prometheus:v3.17.0";
    private static final ObjectMapper JSON = new ObjectMapper();

    private final Story story = new Story();
    private final PrometheusRegistry meter = new PrometheusRegistry();
    private final Counter washes = Counter.builder().name("washes_total").help("Finished washes").labelNames("size", "result").register(meter);
    private final Gauge running = Gauge.builder().name("machines_running").help("Machines running now").register(meter);
    private final Histogram minutes = Histogram.builder().name("wash_minutes").help("How long a wash takes")
            .classicOnly().classicUpperBounds(30, 45, 60, 90).register(meter);
    private String prometheus;

    private LaundryShop() {
    }

    public static void main(String[] args) throws Exception {
        System.out.print(run());
    }

    public static String run() throws Exception {
        LaundryShop shop = new LaundryShop();
        HTTPServer numbers = HTTPServer.builder().inetAddress(InetAddress.getLoopbackAddress()).port(0).registry(shop.meter).buildAndStart();
        try {
            Testcontainers.exposeHostPorts(numbers.getPort());
            try (var server = Servers.local(IMAGE, 128, 9090).withAccessToHost(true)
                    .withCopyToContainer(Transferable.of(read("prometheus.yaml").replace("@PORT@", "" + numbers.getPort())), "/etc/prometheus/prometheus.yml")
                    .withCopyToContainer(Transferable.of(read("rules.yaml")), "/etc/prometheus/rules.yaml")
                    .waitingFor(Wait.forHttp("/-/ready").forPort(9090))) {
                server.start();
                shop.prometheus = "http://127.0.0.1:" + server.getMappedPort(9090) + "/api/v1";
                shop.day(numbers);
            }
        } finally {
            numbers.close();
        }
        return shop.story.text();
    }

    private void day(HTTPServer numbers) throws Exception {
        story.moment("THE METER");
        wash("small", "clean", 60, 25);
        wash("small", "clean", 20, 40);
        wash("big", "clean", 20, 80);
        running.set(3);
        Http.get("http://127.0.0.1:" + numbers.getPort() + "/metrics").body().lines()
                .filter(line -> line.startsWith("washes_total") || line.startsWith("machines_running")).forEach(story::say);

        story.moment("QUESTIONS ABOUT WASHING");
        Http.waitUntil("Prometheus has read the meter", () -> ask("sum(washes_total)").equals("100"));
        story.say("all washes: " + ask("sum(washes_total)"));
        story.say("small ones: " + ask("sum(washes_total{size=\"small\"})"));
        story.say("machines running now: " + ask("machines_running"));

        story.moment("HOW LONG DOES A WASH TAKE?");
        story.say("washes done within 45 minutes: " + ask("wash_minutes_bucket{le=\"45.0\"}") + " of " + ask("wash_minutes_count"));
        story.say("nine out of ten are done within about " + ask("histogram_quantile(0.9, wash_minutes_bucket)") + " minutes");

        story.moment("THE ALARM");
        story.say("alarms: " + alarms());
        wash("big", "failed", 5, 80);
        Http.waitUntil("the failed washes are read", () -> ask("sum(washes_total)").equals("105"));
        Thread.sleep(3000);
        story.say("5 washes fail, that can happen, alarms: " + alarms());
        wash("big", "failed", 15, 80);
        Http.waitUntil("the alarm rings", () -> !alarms().isEmpty());
        story.say("15 more fail, and the owner is woken up: " + alarms());

        story.moment("SILENCE IS A SIGN TOO");
        numbers.close();
        Http.waitUntil("the silence is noticed", () -> alarms().contains("ShopIsSilent"));
        story.say("the shop's computer is switched off, answers from it: " + ask("up{job=\"laundry\"}"));
        story.say("the owner is woken up: ShopIsSilent");
    }

    private void wash(String size, String result, int times, int duration) {
        washes.labelValues(size, result).inc(times);
        for (int i = 0; i < times; i++) {
            minutes.observe(duration);
        }
    }

    /** Asks one question in Prometheus' own language and returns the one number it answers. */
    private String ask(String question) throws Exception {
        JsonNode result = JSON.readTree(Http.get(prometheus + "/query?query=" + URLEncoder.encode(question, StandardCharsets.UTF_8)).body())
                .at("/data/result");
        return result.isEmpty() ? "nothing" : result.get(0).get("value").get(1).asText();
    }

    private List<String> alarms() throws Exception {
        JsonNode alarms = JSON.readTree(Http.get(prometheus + "/alerts").body()).at("/data/alerts");
        return StreamSupport.stream(alarms.spliterator(), false).filter(a -> a.get("state").asText().equals("firing"))
                .map(a -> a.at("/labels/alertname").asText()).sorted().toList();
    }

    private static String read(String file) throws IOException {
        try (InputStream in = LaundryShop.class.getResourceAsStream("/" + file)) {
            return new String(in.readAllBytes(), StandardCharsets.UTF_8);
        }
    }
}
