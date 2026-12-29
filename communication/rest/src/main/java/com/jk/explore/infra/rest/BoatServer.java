package com.jk.explore.infra.rest;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Stream;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

/** Boats as resources: every boat has an address, and the HTTP method says what should happen to it. */
final class BoatServer implements AutoCloseable {

    /** What goes back to the caller. */
    private record Reply(int status, Object body, Map<String, String> headers) {
        Reply(int status, Object body) {
            this(status, body, Map.of());
        }
    }

    private static final int PAGE = 3;

    private final JsonMapper json = JsonMapper.builder().build();
    private final TreeMap<Integer, Boat> boats = new TreeMap<>();
    private final HttpServer server;
    private int lastId;

    BoatServer() throws IOException {
        server = HttpServer.create(new InetSocketAddress(InetAddress.getLoopbackAddress(), 0), 0);
        server.createContext("/boats", this::handle);
        server.start();
    }

    URI address() {
        return URI.create("http://" + server.getAddress().getAddress().getHostAddress() + ":" + server.getAddress().getPort());
    }

    private synchronized void handle(HttpExchange call) throws IOException {
        try (call) {
            Reply reply;
            try {
                reply = route(call);
            } catch (JacksonException | NumberFormatException e) {
                reply = new Reply(400, Map.of("error", "that is not a boat"));
            }
            byte[] body = reply.body() == null ? new byte[0] : json.writeValueAsString(reply.body()).getBytes(StandardCharsets.UTF_8);
            reply.headers().forEach(call.getResponseHeaders()::set);
            if (body.length > 0) {
                call.getResponseHeaders().set("Content-Type", "application/json");
            }
            call.sendResponseHeaders(reply.status(), body.length == 0 ? -1 : body.length);
            if (body.length > 0) {
                call.getResponseBody().write(body);
            }
        }
    }

    private Reply route(HttpExchange call) {
        String[] path = call.getRequestURI().getPath().split("/");
        String method = call.getRequestMethod();
        if (path.length == 2) {
            return switch (method) {
                case "GET" -> list(call.getRequestURI().getQuery());
                case "POST" -> create(json.readTree(call.getRequestBody()));
                default -> notAllowed("GET, POST");
            };
        }
        int id = Integer.parseInt(path[2]);
        return switch (method) {
            case "GET" -> read(id, call.getRequestHeaders().getFirst("If-None-Match"));
            case "PUT" -> replace(id, json.readTree(call.getRequestBody()), call.getRequestHeaders().getFirst("If-Match"));
            case "DELETE" -> boats.remove(id) == null ? notFound() : new Reply(204, null);
            default -> notAllowed("GET, PUT, DELETE");
        };
    }

    private Reply list(String query) {
        int after = query == null ? 0 : Integer.parseInt(query.substring("after=".length()));
        Stream<Boat> rest = boats.tailMap(after, false).values().stream();
        List<Boat> page = rest.limit(PAGE).toList();
        boolean more = !page.isEmpty() && boats.higherKey(page.getLast().id()) != null;
        return new Reply(200, page, more ? Map.of("Link", "/boats?after=" + page.getLast().id()) : Map.of());
    }

    private Reply create(JsonNode wish) {
        String problem = problem(wish);
        if (problem != null) {
            return new Reply(400, Map.of("error", problem));
        }
        Boat boat = new Boat(++lastId, wish.get("name").asString(), wish.get("seats").asInt(), 1);
        boats.put(boat.id(), boat);
        return new Reply(201, boat, Map.of("Location", "/boats/" + boat.id()));
    }

    private Reply read(int id, String known) {
        Boat boat = boats.get(id);
        if (boat == null) {
            return notFound();
        }
        Map<String, String> tag = Map.of("ETag", tag(boat));
        return tag(boat).equals(known) ? new Reply(304, null, tag) : new Reply(200, boat, tag);
    }

    private Reply replace(int id, JsonNode wish, String expected) {
        Boat old = boats.get(id);
        if (old == null) {
            return notFound();
        }
        String problem = problem(wish);
        if (problem != null) {
            return new Reply(400, Map.of("error", problem));
        }
        if (expected != null && !expected.equals(tag(old))) {
            return new Reply(412, Map.of("error", "somebody else changed this boat"));
        }
        Boat changed = new Boat(id, wish.get("name").asString(), wish.get("seats").asInt(), old.version() + 1);
        boats.put(id, changed);
        return new Reply(200, changed, Map.of("ETag", tag(changed)));
    }

    private static String problem(JsonNode wish) {
        if (wish == null || !wish.path("name").isString() || !wish.path("seats").isInt()) {
            return "a boat needs a name and seats";
        }
        return wish.get("seats").asInt() < 1 ? "a boat needs at least 1 seat" : null;
    }

    private static Reply notFound() {
        return new Reply(404, Map.of("error", "no such boat"));
    }

    private static Reply notAllowed(String allowed) {
        return new Reply(405, Map.of("error", "not possible here"), Map.of("Allow", allowed));
    }

    private static String tag(Boat boat) {
        return "\"v" + boat.version() + "\"";
    }

    @Override
    public void close() {
        server.stop(0);
    }
}
