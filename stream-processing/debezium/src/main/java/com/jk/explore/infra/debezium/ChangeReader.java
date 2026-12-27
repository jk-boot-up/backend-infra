package com.jk.explore.infra.debezium;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.debezium.engine.ChangeEvent;
import io.debezium.engine.DebeziumEngine;
import io.debezium.engine.format.Json;
import java.io.IOException;
import java.nio.file.Path;
import java.util.Properties;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;

/** Listens to the changes of one table and turns each into a short sentence. */
final class ChangeReader implements AutoCloseable {

    private final BlockingQueue<String> changes = new LinkedBlockingQueue<>();
    private final ObjectMapper json = new ObjectMapper();
    private final ExecutorService thread = Executors.newSingleThreadExecutor();
    private final DebeziumEngine<ChangeEvent<String, String>> engine;

    /** The file remembers the place in the diary, so the next reader can carry on. */
    ChangeReader(int port, Path placeFile) {
        Properties settings = new Properties();
        settings.setProperty("name", "website");
        settings.setProperty("connector.class", "io.debezium.connector.postgresql.PostgresConnector");
        settings.setProperty("offset.storage", "org.apache.kafka.connect.storage.FileOffsetBackingStore");
        settings.setProperty("offset.storage.file.filename", placeFile.toString());
        settings.setProperty("offset.flush.interval.ms", "0");
        settings.setProperty("database.hostname", "127.0.0.1");
        settings.setProperty("database.port", String.valueOf(port));
        settings.setProperty("database.user", "postgres");
        settings.setProperty("database.password", "story-only");
        settings.setProperty("database.dbname", "postgres");
        settings.setProperty("topic.prefix", "shop");
        settings.setProperty("table.include.list", "public.things");
        settings.setProperty("plugin.name", "pgoutput");
        settings.setProperty("tombstones.on.delete", "false");
        settings.setProperty("converter.schemas.enable", "false");
        engine = DebeziumEngine.create(Json.class).using(settings).notifying(event -> changes.add(sentence(event.value()))).build();
        thread.execute(engine);
    }

    String next() throws InterruptedException {
        String change = changes.poll(60, TimeUnit.SECONDS);
        if (change == null) {
            throw new IllegalStateException("No change arrived in a minute");
        }
        return change;
    }

    private String sentence(String event) {
        try {
            JsonNode change = json.readTree(event);
            JsonNode before = change.path("before");
            JsonNode after = change.path("after");
            return switch (change.path("op").asText()) {
                case "r" -> "already there: " + thing(after);
                case "c" -> "new: " + thing(after);
                case "u" -> "changed: " + thing(before) + "  ->  " + thing(after);
                case "d" -> "gone: " + thing(before);
                default -> event;
            };
        } catch (IOException e) {
            throw new IllegalStateException(e);
        }
    }

    private static String thing(JsonNode thing) {
        return thing.path("name").asText() + ", " + thing.path("price").asInt() + (thing.path("sold").asBoolean() ? ", SOLD" : "");
    }

    @Override
    public void close() throws IOException {
        engine.close();
        thread.shutdown();
        try {
            thread.awaitTermination(30, TimeUnit.SECONDS);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
