package com.jk.explore.infra.springcloudgateway;

import java.util.Map;
import java.util.TreeMap;
import org.springframework.boot.WebApplicationType;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.context.ConfigurableApplicationContext;

/** A day in the life of a music school's app. */
public final class MusicSchool {

    private MusicSchool() {
    }

    public static void main(String[] args) throws Exception {
        System.out.print(run());
    }

    public static String run() throws Exception {
        Story story = new Story();
        try (Backend lessons = new Backend("piano on Monday"); Backend teachers = new Backend("Ms. Lind");
                Backend payments = new Backend("paid, thank you");
                ConfigurableApplicationContext gateway = new SpringApplicationBuilder(SchoolGateway.class).web(WebApplicationType.REACTIVE)
                        .properties(Map.of("server.port", "0", "server.address", "127.0.0.1", "spring.main.banner-mode", "off",
                                "logging.level.root", "OFF", "lessons", at(lessons), "teachers", at(teachers), "payments", at(payments)))
                        .run()) {
            day(story, "http://127.0.0.1:" + gateway.getEnvironment().getProperty("local.server.port"), lessons, teachers, payments);
        }
        return story.text();
    }

    private static void day(Story story, String app, Backend lessons, Backend teachers, Backend payments) throws Exception {
        story.moment("ONE ADDRESS FOR EVERYTHING");
        story.say("/lessons/today: " + Http.get(app + "/lessons/today").body());
        story.say("/teachers/piano: " + Http.get(app + "/teachers/piano").body());

        story.moment("OLD ADDRESSES STILL WORK");
        Http.get(app + "/staff/violin");
        story.say("the app asks for /staff/violin, the program sees " + teachers.lastPath());

        story.moment("EVERYONE GETS A NUMBER");
        story.say("this was request number " + teachers.lastHeader("X-Request-Number"));

        story.moment("A HICCUP");
        int before = lessons.calls();
        lessons.failNext(2);
        story.say("the lessons program fails twice, the app reads: " + Http.get(app + "/lessons/today").body());
        story.say("tries it took: " + (lessons.calls() - before));

        story.moment("PAYMENTS ARE DOWN");
        payments.answerWith(500);
        Map<String, Integer> answers = new TreeMap<>();
        for (int i = 0; i < 20; i++) {
            answers.merge(Http.get(app + "/payments/42").body(), 1, Integer::sum);
        }
        answers.forEach((answer, count) -> story.say(count + " times: \"" + answer + "\""));

        story.moment("LEAVING IT ALONE");
        story.say("20 requests came in, the broken program was asked: " + payments.calls() + " times");
        story.say("lessons still work: " + Http.get(app + "/lessons/today").body());
    }

    private static String at(Backend backend) {
        return "http://127.0.0.1:" + backend.port();
    }
}
