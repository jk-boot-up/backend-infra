package com.jk.explore.infra.dockercompose;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.time.Instant;

/** A corner cafe opens in the morning: kitchen, waiters and till, all described in one file. */
public final class CornerCafe {

    private final Commands commands = new Commands();
    private final Story story = new Story();

    private CornerCafe() {
    }

    public static void main(String[] args) throws Exception {
        System.out.print(run());
    }

    public static String run() throws Exception {
        CornerCafe cafe = new CornerCafe();
        cafe.compose("down", "--volumes");
        try {
            cafe.day();
        } finally {
            cafe.compose("down", "--volumes");
        }
        return cafe.story.text();
    }

    private void day() throws Exception {
        story.moment("ONE FILE, ONE COMMAND");
        compose("up", "--detach", "--wait");
        story.say("the cafe is open: " + String.join(", ", compose("ps", "--services", "--status", "running").lines().sorted().toList()));

        story.moment("WHO WAITS FOR WHOM?");
        Instant stove = Instant.parse(inspect("kitchen", "{{.State.StartedAt}}"));
        Instant till = Instant.parse(inspect("till", "{{.State.StartedAt}}"));
        story.say("the stove needs 2 seconds, the till waited for it: " + (Duration.between(stove, till).toMillis() >= 2000));

        story.moment("CALLING BY NAME");
        story.say("the till calls \"kitchen\": " + inside("till", "wget -q -O- http://kitchen:8080/soup"));

        story.moment("ONLY ONE DOOR TO THE STREET");
        story.say("a guest at the till reads the menu: " + menu());
        story.say("doors of the kitchen to the street: " + inspect("kitchen", "{{len .NetworkSettings.Ports}}"));

        story.moment("LUNCH TIME");
        compose("up", "--detach", "--wait", "--scale", "waiter=3");
        story.say("waiters now: " + count("waiter"));
        story.say("the name \"waiter\" leads to addresses: " + inside("till", "nslookup waiter 127.0.0.11 | grep -A 99 Name | grep -c '^Address'"));

        story.moment("A NEW MENU");
        String kitchenBefore = id("kitchen");
        String tillBefore = id("till");
        commands.set("MENU", "soup and cake");
        compose("up", "--detach", "--wait", "--scale", "waiter=3");
        story.say("the menu says: " + menu());
        story.say("the till was replaced: " + !id("till").equals(tillBefore) + ", the kitchen kept cooking: " + id("kitchen").equals(kitchenBefore));

        story.moment("A WAITER FAINTS");
        String waiter = id("waiter");
        commands.run("docker", "exec", waiter, "killall", "httpd");
        waitUntilBack(waiter);
        story.say("he is back on his feet, times he was helped up: " + commands.run("docker", "inspect", "--format", "{{.RestartCount}}", waiter));

        story.moment("CLOSING TIME");
        inside("till", "echo 'lovely cake' > /book/today");
        compose("down");
        story.say("one command, still here: " + compose("ps", "--all", "--quiet").lines().count());
        compose("up", "--detach", "--wait");
        story.say("the next morning, in the guest book: " + inside("till", "cat /book/today"));
    }

    private String menu() throws Exception {
        String address = compose("port", "till", "8080");
        HttpRequest request = HttpRequest.newBuilder(URI.create("http://" + address + "/menu")).timeout(Duration.ofSeconds(5)).build();
        return HttpClient.newHttpClient().send(request, HttpResponse.BodyHandlers.ofString()).body().strip();
    }

    private void waitUntilBack(String container) throws Exception {
        for (int i = 0; i < 100; i++) {
            String state = commands.run("docker", "inspect", "--format", "{{.RestartCount}} {{.State.Running}}", container);
            if (!state.startsWith("0") && state.endsWith("true")) {
                return;
            }
            Thread.sleep(100);
        }
        throw new IllegalStateException("The waiter did not come back");
    }

    private long count(String service) throws Exception {
        return compose("ps", "--quiet", service).lines().count();
    }

    private String id(String service) throws Exception {
        return compose("ps", "--quiet", service).lines().findFirst().orElseThrow();
    }

    private String inspect(String service, String what) throws Exception {
        return commands.run("docker", "inspect", "--format", what, id(service));
    }

    private String inside(String service, String command) throws Exception {
        return compose("exec", "--no-TTY", service, "sh", "-c", command);
    }

    private String compose(String... rest) throws Exception {
        String[] all = new String[rest.length + 2];
        all[0] = "docker";
        all[1] = "compose";
        System.arraycopy(rest, 0, all, 2, rest.length);
        return commands.run(all);
    }
}
