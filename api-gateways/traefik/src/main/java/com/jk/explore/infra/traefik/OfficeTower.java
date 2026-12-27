package com.jk.explore.infra.traefik;

import java.util.Map;
import java.util.TreeMap;
import org.testcontainers.Testcontainers;
import org.testcontainers.containers.GenericContainer;
import org.testcontainers.containers.wait.strategy.Wait;
import org.testcontainers.images.builder.Transferable;

/** The reception desk of an office tower. */
public final class OfficeTower {

    static final String IMAGE = "traefik:v3.8.3";
    /** Name "guest", password "please", in the form Traefik expects. */
    private static final String GUEST = "guest:{SHA}yuNVthW2ExPnotQtDGUPcF3D2U4=";

    private OfficeTower() {
    }

    public static void main(String[] args) throws Exception {
        System.out.print(run());
    }

    public static String run() throws Exception {
        Story story = new Story();
        try (Backend bank = new Backend("the bank"); Backend studio = new Backend("the studio"); Backend newStudio = new Backend("the new studio")) {
            Testcontainers.exposeHostPorts(bank.port(), studio.port(), newStudio.port());
            try (var desk = Servers.local(IMAGE, 96, 80, 8080).withAccessToHost(true)
                    .withCopyToContainer(Transferable.of(route("bank", "Host(`bank.tower`)", "", bank)), "/tower/bank.yaml")
                    .withCommand("--entrypoints.web.address=:80", "--providers.file.directory=/tower", "--providers.file.watch=true",
                            "--ping=true", "--global.sendanonymoususage=false", "--global.checknewversion=false")
                    .waitingFor(Wait.forHttp("/ping").forPort(8080))) {
                desk.start();
                day(story, desk, "http://127.0.0.1:" + desk.getMappedPort(80), bank, studio, newStudio);
            }
        }
        return story.text();
    }

    private static void day(Story story, GenericContainer<?> desk, String door, Backend bank, Backend studio, Backend newStudio) throws Exception {
        story.moment("WHO ARE YOU VISITING?");
        Http.waitUntil("the bank's route works", () -> visit(door, "bank.tower", "/").equals("the bank"));
        story.say("bank.tower: " + visit(door, "bank.tower", "/"));
        story.say("studio.tower: " + visit(door, "studio.tower", "/"));

        story.moment("A COMPANY MOVES IN");
        put(desk, "studio", route("studio", "Host(`studio.tower`)", "", studio));
        Http.waitUntil("the studio's route works", () -> visit(door, "studio.tower", "/").equals("the studio"));
        story.say("one file is added, nothing is restarted, studio.tower: " + visit(door, "studio.tower", "/"));

        story.moment("\"THIRD FLOOR, PLEASE\"");
        put(desk, "floor", route("floor", "Host(`tower`) && PathPrefix(`/third-floor`)", """
                      stripPrefix: { prefixes: [ /third-floor ] }
                """, studio));
        Http.waitUntil("the floor's route works", () -> visit(door, "tower", "/third-floor/coffee").equals("the studio"));
        story.say("the visitor asks for /third-floor/coffee, the studio sees: " + studio.lastPath());

        story.moment("THE GUARD");
        put(desk, "vault", route("vault", "Host(`vault.tower`)", """
                      basicAuth: { users: [ "%s" ] }
                """.formatted(GUEST), bank));
        Http.waitUntil("the guard is there", () -> Http.get(door + "/", "Host", "vault.tower").statusCode() == 401);
        story.say("without a password: " + Http.get(door + "/", "Host", "vault.tower").statusCode());
        String password = java.util.Base64.getEncoder().encodeToString("guest:please".getBytes(java.nio.charset.StandardCharsets.UTF_8));
        story.say("with the password: " + Http.get(door + "/", "Host", "vault.tower", "Authorization", "Basic " + password).body());

        story.moment("NEW FURNITURE FOR SOME");
        put(desk, "studio", """
                http:
                  routers:
                    studio: { rule: "Host(`studio.tower`)", service: both, entryPoints: [ web ] }
                  services:
                    both:
                      weighted:
                        services: [ { name: old, weight: 3 }, { name: new, weight: 1 } ]
                    old: { loadBalancer: { servers: [ { url: "http://host.testcontainers.internal:%d" } ] } }
                    new: { loadBalancer: { servers: [ { url: "http://host.testcontainers.internal:%d" } ] } }
                """.formatted(studio.port(), newStudio.port()));
        Http.waitUntil("the new studio is shown", () -> visit(door, "studio.tower", "/").equals("the new studio"));
        Map<String, Integer> seen = new TreeMap<>();
        for (int i = 0; i < 40; i++) {
            seen.merge(visit(door, "studio.tower", "/"), 1, Integer::sum);
        }
        story.say("40 visitors: " + seen);

        story.moment("A COMPANY MOVES OUT");
        desk.execInContainer("rm", "/tower/studio.yaml");
        Http.waitUntil("the studio's route is gone", () -> visit(door, "studio.tower", "/").startsWith("404"));
        story.say("the file is deleted, studio.tower: " + visit(door, "studio.tower", "/"));
        story.say("bank.tower never noticed: " + visit(door, "bank.tower", "/"));
    }

    private static String visit(String door, String name, String path) throws Exception {
        var answer = Http.get(door + path, "Host", name);
        return answer.statusCode() == 200 ? answer.body() : answer.statusCode() + " nobody here by that name";
    }

    private static void put(GenericContainer<?> desk, String name, String content) {
        desk.copyFileToContainer(Transferable.of(content), "/tower/" + name + ".yaml");
    }

    private static String route(String name, String rule, String middleware, Backend backend) {
        String extra = middleware.isEmpty() ? "" : "  middlewares:\n    " + name + ":\n" + middleware;
        return "http:\n  routers:\n    " + name + ":\n      rule: \"" + rule + "\"\n      service: " + name + "\n      entryPoints: [ web ]\n"
                + (middleware.isEmpty() ? "" : "      middlewares: [ " + name + " ]\n") + extra
                + "  services:\n    " + name + ":\n      loadBalancer:\n        servers:\n          - url: \"http://host.testcontainers.internal:" + backend.port() + "\"\n";
    }
}
