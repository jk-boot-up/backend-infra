package com.jk.explore.infra.rest;

import java.net.http.HttpResponse;

/** A boat rental at a lake, and an app that has never seen its program from the inside. */
public final class BoatRental {

    private BoatRental() {
    }

    public static void main(String[] args) throws Exception {
        System.out.print(run());
    }

    public static String run() throws Exception {
        Story story = new Story();
        try (BoatServer server = new BoatServer(); Phone phone = new Phone(server.address())) {

            story.moment("A NEW BOAT");
            HttpResponse<String> created = phone.send("POST", "/boats", boat("Swan", 4));
            String address = created.headers().firstValue("Location").orElseThrow();
            story.say("POST /boats: " + created.statusCode() + ", it lives at " + address);

            story.moment("EVERY BOAT HAS AN ADDRESS");
            HttpResponse<String> swan = phone.send("GET", address, null);
            story.say("GET " + address + ": " + swan.statusCode() + " " + swan.body());

            story.moment("SAY IT TWICE");
            phone.send("PUT", address, boat("Swan", 5));
            String after = phone.send("PUT", address, boat("Swan", 5)).body();
            story.say("PUT the same boat twice, seats: " + (after.contains("\"seats\":5") ? 5 : "?") + ", still one boat");
            phone.send("POST", "/boats", boat("Duck", 2));
            phone.send("POST", "/boats", boat("Duck", 2));
            story.say("POST the same boat twice, boats named Duck: " + count(phone.send("GET", "/boats", null).body(), "Duck"));

            story.moment("THE NUMBER TELLS WHAT HAPPENED");
            story.say("GET /boats/99: " + answer(phone.send("GET", "/boats/99", null)));
            story.say("POST a boat with 0 seats: " + answer(phone.send("POST", "/boats", boat("Leaf", 0))));
            story.say("DELETE /boats, all of them: " + answer(phone.send("DELETE", "/boats", null)));
            story.say("DELETE /boats/3: " + phone.send("DELETE", "/boats/3", null).statusCode()
                    + ", and once more: " + phone.send("DELETE", "/boats/3", null).statusCode());

            story.moment("NOTHING NEW");
            HttpResponse<String> first = phone.send("GET", address, null);
            String tag = first.headers().firstValue("ETag").orElseThrow();
            HttpResponse<String> again = phone.send("GET", address, null, "If-None-Match", tag);
            story.say("I already have version " + tag + ": " + again.statusCode() + ", letters sent: " + again.body().length()
                    + " instead of " + first.body().length());

            story.moment("TWO PEOPLE, ONE BOAT");
            story.say("Ann and Bob both read version " + tag);
            story.say("Ann saves: " + phone.send("PUT", address, boat("White Swan", 5), "If-Match", tag).statusCode());
            story.say("Bob saves: " + answer(phone.send("PUT", address, boat("Swan", 6), "If-Match", tag)));

            story.moment("PAGE BY PAGE");
            for (int i = 1; i <= 5; i++) {
                phone.send("POST", "/boats", boat("Kayak " + i, 1));
            }
            String next = "/boats";
            while (next != null) {
                HttpResponse<String> page = phone.send("GET", next, null);
                String here = next;
                next = page.headers().firstValue("Link").orElse(null);
                story.say("GET " + here + ": " + boats(count(page.body(), "\"id\"")) + ", next page: "
                        + (next == null ? "none" : next));
            }
        }
        return story.text();
    }

    private static String boat(String name, int seats) {
        return "{\"name\":\"" + name + "\",\"seats\":" + seats + "}";
    }

    private static String boats(int count) {
        return count + (count == 1 ? " boat" : " boats");
    }

    private static String answer(HttpResponse<String> response) {
        return response.statusCode() + " " + response.body();
    }

    private static int count(String text, String part) {
        return text.split(part, -1).length - 1;
    }
}
