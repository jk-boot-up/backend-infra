package com.jk.explore.infra.dockercompose;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Runs the same commands you would type yourself. */
final class Commands {

    /** What a command printed, and whether it was happy (0) or not. */
    record Answer(int code, String text) {
    }

    private final Map<String, String> settings = new HashMap<>();

    /** An environment variable for every later command. */
    void set(String name, String value) {
        settings.put(name, value);
    }

    /** Runs a command that has to work, and returns what it printed. */
    String run(String... command) throws IOException, InterruptedException {
        Answer answer = attempt(command);
        if (answer.code() != 0) {
            throw new IllegalStateException(String.join(" ", command) + "\n" + answer.text());
        }
        return answer.text();
    }

    /** Runs a command that is allowed to fail. */
    Answer attempt(String... command) throws IOException, InterruptedException {
        ProcessBuilder builder = new ProcessBuilder(List.of(command)).redirectErrorStream(true);
        builder.environment().putAll(settings);
        Process process = builder.start();
        process.getOutputStream().close();
        String text = new String(process.getInputStream().readAllBytes(), StandardCharsets.UTF_8).strip();
        return new Answer(process.waitFor(), text);
    }
}
