package com.jk.explore.infra.pact;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.stream.Stream;

/** A dance school orders costumes from a tailor. Both have their own program, and both want to change it at any time. */
public final class DanceSchool {

    private static final String SHEET = "{\"dancer\": \"Lea\", \"size\": 122, \"colour\": \"red\", \"price\": 40}";

    private DanceSchool() {
    }

    public static void main(String[] args) throws Exception {
        System.out.print(run());
    }

    public static String run() throws Exception {
        Story story = new Story();
        Path folder = Files.createTempDirectory("agreement");
        try {
            story.moment("TWO TEAMS, ONE SHEET");
            try (Tailor tailor = new Tailor(SHEET)) {
                story.say("today: " + Measurements.costumeOf("http://127.0.0.1:" + tailor.port(), "Lea"));
            }
            String renamed = SHEET.replace("size", "height");
            try (Tailor tailor = new Tailor(renamed)) {
                story.say("the tailor calls it 'height' now, the school finds out on the day: "
                        + Measurements.costumeOf("http://127.0.0.1:" + tailor.port(), "Lea"));
            }

            story.moment("WRITE DOWN WHAT YOU NEED");
            story.say("the school practises with a stand-in: " + Agreement.practise(folder));
            String agreement = Files.readString(Agreement.file(folder));
            story.say("a file is written, it mentions size: " + agreement.contains("size") + ", colour: " + agreement.contains("colour")
                    + ", price: " + agreement.contains("price"));

            story.moment("THE TAILOR LOOKS INTO IT");
            story.say("his real program, checked against the file: " + check(folder, SHEET));

            story.moment("WHAT HE MAY CHANGE");
            story.say("another size and colour:      " + check(folder, "{\"size\": 140, \"colour\": \"green\"}"));
            story.say("something new on the sheet:   " + check(folder, SHEET.replace("}", ", \"buttons\": 6}")));
            story.say("the price is gone, nobody at the school reads it: " + check(folder, SHEET.replace(", \"price\": 40", "")));

            story.moment("WHAT HE MAY NOT CHANGE");
            story.say("'size' becomes 'height':      " + check(folder, renamed));
            story.say("the size as a word:           " + check(folder, SHEET.replace("122", "\"small\"")));
            story.say("he hears it before anybody gets a wrong costume");
        } finally {
            tidyUp(folder);
        }
        return story.text();
    }

    private static String check(Path folder, String sheet) throws Exception {
        try (Tailor tailor = new Tailor(sheet)) {
            List<String> problems = Agreement.problems(folder, tailor.port());
            return problems.isEmpty() ? "fine" : "not as agreed";
        }
    }

    private static void tidyUp(Path folder) throws IOException {
        try (Stream<Path> files = Files.list(folder)) {
            for (Path file : files.toList()) {
                Files.delete(file);
            }
        }
        Files.delete(folder);
    }
}
