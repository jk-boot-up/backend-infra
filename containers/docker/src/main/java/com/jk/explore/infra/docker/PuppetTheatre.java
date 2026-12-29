package com.jk.explore.infra.docker;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.Duration;

/** A travelling puppet theatre packs its whole stage into a trunk, and plays the same show in every town. */
public final class PuppetTheatre {

    private static final String LABEL = "infra-story=puppet-theatre";
    private static final String IMAGE = "infra-puppet-theatre";
    private static final String BOOK = "infra-puppet-guest-book";
    private static final String STREET = "infra-puppet-street";
    private static final HttpClient VISITOR = HttpClient.newHttpClient();

    private final Commands commands = new Commands();
    private final Story story = new Story();

    private PuppetTheatre() {
    }

    public static void main(String[] args) throws Exception {
        System.out.print(run());
    }

    public static String run() throws Exception {
        PuppetTheatre theatre = new PuppetTheatre();
        theatre.cleanUp();
        try {
            theatre.season();
        } finally {
            theatre.cleanUp();
        }
        return theatre.story.text();
    }

    private void season() throws Exception {
        story.moment("PACKING THE TRUNK");
        Path stage = Path.of("stage");
        docker("build", "--quiet", "--label", LABEL, "--tag", IMAGE + ":monday", stage.toString());
        story.say("stage, puppets and play are packed: " + !docker("image", "ls", "--quiet", IMAGE + ":monday").isEmpty());

        story.moment("TWO TOWNS, ONE SHOW");
        open("north", "monday");
        open("south", "monday");
        story.say("north town sees: " + visit("north"));
        story.say("south town sees: " + visit("south"));
        story.say("both came out of the same trunk: " + inspect("north", "{{.Image}}").equals(inspect("south", "{{.Image}}")));

        story.moment("ONE NEW LINE");
        newLine(stage);

        story.moment("SCRIBBLES ON THE STAGE");
        inside("north", "echo dragon > /tmp/scribble");
        story.say("somebody draws on the stage in north town, still there: " + hasScribble("north"));
        story.say("the same drawing in south town: " + hasScribble("south"));
        docker("rm", "--force", name("north"));
        open("north", "monday");
        story.say("north town opens a fresh trunk, still there: " + hasScribble("north"));

        story.moment("THE GUEST BOOK");
        docker("volume", "create", "--label", LABEL, BOOK);
        once("--volume", BOOK + ":/book", IMAGE + ":monday", "sh", "-c", "echo 'What a dragon!' >> /book/guests");
        story.say("a guest writes into the book, and that stage is taken down");
        story.say("the next stage opens the same book: " + once("--volume", BOOK + ":/book", IMAGE + ":monday", "cat", "/book/guests"));

        story.moment("THE TICKET BOOTH");
        docker("network", "create", "--label", LABEL, STREET);
        docker("network", "connect", "--alias", "theatre", STREET, name("south"));
        String ask = "wget -q -T 3 -O- http://theatre:8080/play.txt";
        story.say("the booth in the same street asks for \"theatre\": " + once("--network", STREET, IMAGE + ":monday", "sh", "-c", ask));
        story.say("somebody in another street asks: " + once(IMAGE + ":monday", "sh", "-c", ask + " 2>/dev/null || echo nobody by that name"));

        story.moment("A GREEDY PUPPET");
        docker("run", "--detach", "--label", LABEL, "--name", name("greedy"), "--memory", "16m", "--memory-swap", "16m",
                IMAGE + ":monday", "sh", "-c", "tail /dev/zero");
        docker("wait", name("greedy"));
        story.say("one puppet may use 16 MB and wants more and more, stopped by Docker: " + inspect("greedy", "{{.State.OOMKilled}}"));
        story.say("meanwhile, north town sees: " + visit("north"));

        story.moment("WHO IS IN CHARGE HERE?");
        story.say("the one on the stage is: " + inside("north", "whoami").text());
        story.say("changes the play while it is on: " + (inside("north", "echo Bananas > /www/play.txt").code() == 0 ? "DONE" : "REFUSED"));

        story.moment("THE CURTAIN FALLS");
        docker("stop", name("south"));
        story.say("Docker asks south town politely to stop, last words: " + docker("logs", name("south")));
        story.say("it ended well: " + inspect("south", "{{.State.ExitCode}}").equals("0"));
    }

    /** Changes one line of the play, packs again, and looks which parts Docker had to make anew. */
    private void newLine(Path stage) throws Exception {
        Path tuesday = Files.createTempDirectory("stage");
        for (String file : new String[] {"Dockerfile", "start.sh", "play.txt"}) {
            Files.copy(stage.resolve(file), tuesday.resolve(file));
        }
        // The second line makes this play new in every run, so an old copy is never found.
        Files.writeString(tuesday.resolve("play.txt"), "The Dragon and the Two Bakers\n" + System.nanoTime() + "\n", StandardOpenOption.TRUNCATE_EXISTING);
        String log = docker("build", "--progress", "plain", "--label", LABEL, "--tag", IMAGE + ":tuesday", tuesday.toString());
        int again = 0;
        int anew = 0;
        for (String line : log.lines().toList()) {
            var step = java.util.regex.Pattern.compile("^(#\\d+) \\[[2-9]/\\d+] ").matcher(line);
            if (step.find()) {
                if (log.contains("\n" + step.group(1) + " CACHED")) {
                    again++;
                } else {
                    anew++;
                }
            }
        }
        story.say("the play has a second baker, parts packed anew: " + anew + ", parts used again: " + again);
        open("east", "tuesday");
        story.say("east town sees: " + visit("east"));
        story.say("north town still sees: " + visit("north"));
    }

    private void open(String town, String day) throws Exception {
        docker("run", "--detach", "--label", LABEL, "--name", name(town), "--memory", "32m", "--memory-swap", "32m",
                "--publish", "127.0.0.1::8080", IMAGE + ":" + day);
    }

    /** Visits a town's stage from outside, and reads the first line of the play. */
    private String visit(String town) throws Exception {
        String address = docker("port", name(town), "8080").lines().findFirst().orElseThrow();
        HttpRequest request = HttpRequest.newBuilder(URI.create("http://" + address + "/play.txt")).timeout(Duration.ofSeconds(5)).build();
        for (int i = 0; ; i++) {
            try {
                return VISITOR.send(request, HttpResponse.BodyHandlers.ofString()).body().lines().findFirst().orElseThrow();
            } catch (IOException notOpenYet) {
                if (i == 50) {
                    throw notOpenYet;
                }
                Thread.sleep(100);
            }
        }
    }

    private boolean hasScribble(String town) throws Exception {
        return inside(town, "cat /tmp/scribble").code() == 0;
    }

    private Commands.Answer inside(String town, String command) throws Exception {
        return commands.attempt("docker", "exec", name(town), "sh", "-c", command);
    }

    /** A stage for one short job. It is removed right after. */
    private String once(String... rest) throws Exception {
        String[] start = {"docker", "run", "--rm", "--label", LABEL, "--memory", "32m", "--memory-swap", "32m"};
        String[] all = java.util.Arrays.copyOf(start, start.length + rest.length);
        System.arraycopy(rest, 0, all, start.length, rest.length);
        return commands.run(all);
    }

    private String inspect(String town, String what) throws Exception {
        return docker("inspect", "--format", what, name(town));
    }

    private static String name(String town) {
        return "infra-puppet-" + town;
    }

    private String docker(String... rest) throws Exception {
        String[] all = new String[rest.length + 1];
        all[0] = "docker";
        System.arraycopy(rest, 0, all, 1, rest.length);
        return commands.run(all);
    }

    /** Removes what this story made, found by its label or its name, and nothing else. */
    private void cleanUp() throws Exception {
        for (String id : docker("ps", "--all", "--quiet", "--filter", "label=" + LABEL).lines().toList()) {
            docker("rm", "--force", "--volumes", id);
        }
        commands.attempt("docker", "network", "rm", STREET);
        commands.attempt("docker", "volume", "rm", BOOK);
        commands.attempt("docker", "image", "rm", IMAGE + ":monday", IMAGE + ":tuesday");
    }
}
