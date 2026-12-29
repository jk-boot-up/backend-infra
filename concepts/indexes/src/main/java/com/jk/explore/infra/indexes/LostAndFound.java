package com.jk.explore.infra.indexes;

import java.util.List;

/** The lost property office of a big railway station: ten thousand things, and people in a hurry. */
public final class LostAndFound {

    private static final List<String> OTHERS = List.of("book", "glove", "hat", "toy");

    private LostAndFound() {
    }

    public static void main(String[] args) {
        System.out.print(run());
    }

    public static String run() {
        Story story = new Story();
        Cabinet cabinet = fullCabinet();

        story.moment("LOOK AT EVERY CARD");
        story.say("ticket 7777: " + cabinet.lookEverywhere(card -> card.ticket() == 7777));

        story.moment("A SORTED LIST ON THE SIDE");
        SortedList byTicket = new SortedList(cabinet, card -> "%05d".formatted(card.ticket()));
        SortedList.Hit ticket = byTicket.find("07777");
        story.say("ticket 7777: " + cabinet.fetch(ticket.places(), ticket.pages()));

        story.moment("TWO WORDS IN THE RIGHT ORDER");
        SortedList byKindAndDay = new SortedList(cabinet, card -> card.kind() + " " + "%03d".formatted(card.day()));
        SortedList.Hit hats = byKindAndDay.find("hat 120");
        story.say("hats of day 120, list sorted by kind and day: " + cabinet.fetch(hats.places(), hats.pages()));
        story.say("everything of day 120, the same list does not help: "
                + cabinet.lookEverywhere(card -> card.day() == 120));

        story.moment("THE ANSWER IS ALREADY THERE");
        SortedList.Hit gloves = byKindAndDay.find("glove");
        story.say("on which days were gloves lost? with the cards: " + cabinet.fetch(gloves.places(), gloves.pages()));
        story.say("the list alone knows it:                        " + new Cabinet.Found(gloves.places().size(), gloves.pages()));

        story.moment("ALMOST EVERYTHING IS AN UMBRELLA");
        SortedList.Hit umbrellas = byKindAndDay.find("umbrella");
        story.say("all umbrellas, through the list: " + cabinet.fetch(umbrellas.places(), umbrellas.pages()));
        story.say("all umbrellas, without the list: " + cabinet.lookEverywhere(card -> card.kind().equals("umbrella")));

        story.moment("EVERY LIST HAS ITS PRICE");
        story.say("one new thing comes in, no list: 1 place to write");
        story.say("one new thing comes in, 2 lists: " + (1 + List.of(byTicket, byKindAndDay).size()) + " places to write");
        story.say("the cabinet has " + cabinet.pages() + " pages, the lists need " + (byTicket.pages() + byKindAndDay.pages()) + " more");
        return story.text();
    }

    /** Six of ten things are umbrellas. About thirty things come in every day. The tickets are torn off a mixed pile. */
    static Cabinet fullCabinet() {
        Cabinet cabinet = new Cabinet();
        for (int i = 0; i < 10_000; i++) {
            String kind = i % 10 < 6 ? "umbrella" : OTHERS.get(i % 10 - 6);
            cabinet.add(new Thing(i * 7919 % 10_000, kind, i / 30, "shelf " + i % 40));
        }
        return cabinet;
    }
}
