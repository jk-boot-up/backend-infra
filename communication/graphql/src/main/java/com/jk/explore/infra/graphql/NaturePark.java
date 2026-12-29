package com.jk.explore.infra.graphql;

import graphql.ExecutionResult;
import java.util.List;
import java.util.Map;

/** A nature park with a guide app: a small phone wants little, a big screen at the entrance wants everything. */
public final class NaturePark {

    private NaturePark() {
    }

    public static void main(String[] args) throws Exception {
        System.out.print(run());
    }

    public static String run() throws Exception {
        Story story = new Story();
        ParkOffice office = new ParkOffice();
        ParkGuide guide = new ParkGuide(office, false);

        story.moment("TOO MUCH, AND STILL NOT ENOUGH");
        ParkOffice.Trail whole = office.trail("Otter River");
        story.say("the phone needs a name and a length, a fixed answer has " + whole.toString().length() + " letters");
        story.say("and the ranger's phone number is not in it: ask a second time");

        story.moment("ASK FOR EXACTLY THAT");
        ExecutionResult small = guide.ask("{ trail(name: \"Otter River\") { name kilometres } }");
        story.say("question: { trail(name: \"Otter River\") { name kilometres } }");
        story.say("answer:   " + small.<Object>getData());

        story.moment("EVERYTHING IN ONE QUESTION");
        ExecutionResult big = guide.ask("{ trail(name: \"Otter River\") { name ranger { name phone } animals { name seen } } }");
        story.say("trail, ranger and animals together: " + big.<Object>getData());

        story.moment("A QUESTION THAT MAKES NO SENSE");
        ExecutionResult wrong = guide.ask("{ trail(name: \"Fox Hill\") { name price } }");
        story.say("ask for the price: " + problem(wrong));
        story.say("the park office was never bothered: " + (wrong.getData() == null));

        story.moment("TELL THE PARK SOMETHING");
        ExecutionResult told = guide.ask(
                "mutation { reportSighting(trail: \"Fox Hill\", animal: \"fox\") { name animals { name seen } } }");
        story.say("I saw a fox, and the answer already has the new count: " + told.<Object>getData());

        story.moment("ONE PART IS MISSING");
        ExecutionResult partly = guide.ask("{ trail(name: \"Fox Hill\") { name weather } }");
        story.say("the weather station is asleep: " + partly.<Object>getData());
        story.say("and a note says where: " + partly.getErrors().getFirst().getPath());

        story.moment("TEN TRIPS TO THE CABINET");
        office.cabinetOpened();
        String everyRanger = "{ trails { name ranger { name } } }";
        guide.ask(everyRanger);
        story.say("10 trails, each with its ranger, cabinet opened: " + office.cabinetOpened() + " times");
        ParkGuide clever = new ParkGuide(office, true);
        ExecutionResult collected = clever.ask(everyRanger);
        story.say("collect the names first, then open it: " + office.cabinetOpened() + " time");
        Map<String, List<Object>> trails = collected.getData();
        story.say("trails in the answer: " + trails.get("trails").size());

        story.moment("A QUESTION WITHOUT END");
        String endless = "{ trails { ranger { trails { ranger { trails { ranger { trails { name } } } } } } } }";
        story.say("trails of the ranger of the trails of the ranger...: " + problem(guide.ask(endless)));
        return story.text();
    }

    private static String problem(ExecutionResult result) {
        return result.getErrors().getFirst().getMessage();
    }
}
