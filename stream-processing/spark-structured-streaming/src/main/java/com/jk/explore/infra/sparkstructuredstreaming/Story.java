package com.jk.explore.infra.sparkstructuredstreaming;

/** Collects what the story prints, so a test can compare the whole run with the golden file. */
final class Story {

    private final StringBuilder text = new StringBuilder();

    /** A new moment in the story. */
    void moment(String title) {
        text.append(text.isEmpty() ? "" : "\n").append("== ").append(title).append(" ==\n");
    }

    void say(String line) {
        text.append("  ").append(line).append('\n');
    }

    String text() {
        return text.toString();
    }
}
