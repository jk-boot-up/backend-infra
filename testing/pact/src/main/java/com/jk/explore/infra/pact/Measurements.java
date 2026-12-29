package com.jk.explore.infra.pact;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.net.http.HttpResponse.BodyHandlers;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** What the dance school does with a costume sheet: it reads the size and the colour, and nothing else. */
final class Measurements {

    private static final Pattern SIZE = Pattern.compile("\"size\"\\s*:\\s*(\\d+)");
    private static final Pattern COLOUR = Pattern.compile("\"colour\"\\s*:\\s*\"(\\w+)\"");

    private Measurements() {
    }

    static String costumeOf(String address, String dancer) throws IOException, InterruptedException {
        try (HttpClient http = HttpClient.newBuilder().version(HttpClient.Version.HTTP_1_1).build()) {
            HttpResponse<String> sheet = http.send(HttpRequest.newBuilder(URI.create(address + "/costume/" + dancer)).build(),
                    BodyHandlers.ofString());
            return "size " + find(SIZE, sheet.body()) + ", " + find(COLOUR, sheet.body());
        }
    }

    private static String find(Pattern what, String sheet) {
        Matcher found = what.matcher(sheet);
        return found.find() ? found.group(1) : "???";
    }
}
