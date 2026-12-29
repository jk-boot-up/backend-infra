package com.jk.explore.infra.jenkins;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.List;
import org.testcontainers.containers.GenericContainer;

/** A village newspaper has to be written, checked, printed and delivered every night, always in the same way. */
public final class VillagePaper {

    private static final String JOB = "village-paper";

    private VillagePaper() {
    }

    public static void main(String[] args) throws Exception {
        System.out.print(run());
    }

    public static String run() throws Exception {
        Story story = new Story();
        try (GenericContainer<?> server = Servers.start();
                Butler jenkins = new Butler("http://127.0.0.1:" + server.getMappedPort(8080))) {
            jenkins.createJob(JOB, jenkinsfile());

            story.moment("THE SAME STEPS EVERY NIGHT");
            jenkins.start(JOB, "The mayor plants a tree");
            String monday = jenkins.waitForLog(JOB, 1, log -> log.contains("May it go out?"));
            for (String line : Butler.news(monday).stream().filter(line -> !line.contains(",")).toList()) {
                story.say(line);
            }

            story.moment("TWO READERS AT ONCE");
            List<String> readers = Butler.news(monday).stream().filter(line -> line.contains(",")).toList();
            readers.stream().filter(line -> line.endsWith("fine")).map(line -> line.replace(",", ":")).sorted().forEach(story::say);
            story.say("both had started before the first one was done: "
                    + readers.subList(0, 2).stream().allMatch(line -> line.endsWith("start")));

            story.moment("ASK THE EDITOR");
            story.say("the paper is printed, delivered: " + Butler.news(monday).contains("the paper is delivered"));
            jenkins.sayYes(JOB, 1);
            monday = jenkins.waitForEnd(JOB, 1);
            story.say("the editor says yes, delivered: " + Butler.news(monday).contains("the paper is delivered"));
            story.say("Monday: " + Butler.result(monday));

            story.moment("A SECRET STAYS SECRET");
            story.say("in the diary: " + Butler.news(monday).stream().filter(line -> line.contains("garage")).findFirst().orElseThrow());
            story.say("the real code is in the diary: " + monday.contains("lab-4711"));

            story.moment("A SPELLING MISTAKE");
            jenkins.start(JOB, "Storm over teh village");
            String tuesday = jenkins.waitForEnd(JOB, 2);
            story.say("Tuesday: " + Butler.result(tuesday));
            story.say("printed: " + Butler.news(tuesday).contains("the paper is printed") + ", delivered: "
                    + Butler.news(tuesday).contains("the paper is delivered"));

            story.moment("ALWAYS TIDY UP");
            List<String> end = Butler.news(tuesday);
            story.say("after the mistake: " + String.join(", ", end.subList(end.size() - 2, end.size())));
            story.say("after a good night: " + Butler.news(monday).getLast());

            story.moment("THE OLD PAPERS");
            String paper = jenkins.get("/job/" + JOB + "/1/artifact/paper.txt");
            story.say("Monday's paper is still there: " + String.join(" / ", paper.lines().toList()));
        }
        return story.text();
    }

    private static String jenkinsfile() throws IOException {
        try (InputStream file = VillagePaper.class.getResourceAsStream("/jenkins/Jenkinsfile")) {
            return new String(file.readAllBytes(), StandardCharsets.UTF_8);
        }
    }
}
