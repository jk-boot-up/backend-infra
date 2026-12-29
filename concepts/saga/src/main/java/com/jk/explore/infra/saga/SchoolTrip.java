package com.jk.explore.infra.saga;

import java.util.List;

/** A school trip needs a bus, a museum and a lunch. Three companies, three phones, and no way to book all at once. */
public final class SchoolTrip {

    private static final int CLASS = 30;

    private SchoolTrip() {
    }

    public static void main(String[] args) {
        System.out.print(run());
    }

    public static String run() {
        Story story = new Story();

        story.moment("A TRIP IN THREE CALLS");
        List<Booking> sunny = companies(40);
        List<String> diary = TripPlanner.newDiary();
        new TripPlanner(sunny, CLASS, diary).plan(TripPlanner.NEVER);
        tell(story, diary);

        story.moment("NO ROOM FOR LUNCH");
        List<Booking> careless = companies(20);
        for (Booking company : careless) {
            company.book(CLASS);
        }
        story.say("the restaurant says no, and nobody does anything: " + seats(careless) + "  <- PAID FOR NOTHING");

        story.moment("UNDO, LAST ONE FIRST");
        List<Booking> full = companies(20);
        diary = TripPlanner.newDiary();
        new TripPlanner(full, CLASS, diary).plan(TripPlanner.NEVER);
        tell(story, diary);
        story.say("seats taken: " + seats(full));

        story.moment("NOBODY PICKS UP");
        List<Booking> busy = companies(20);
        busy.get(1).phoneIsBusy(2);
        diary = TripPlanner.newDiary();
        new TripPlanner(busy, CLASS, diary).plan(TripPlanner.NEVER);
        tell(story, diary.subList(3, diary.size()));
        story.say("seats taken: " + seats(busy));

        story.moment("THE PLANNER FALLS ILL");
        List<Booking> monday = companies(40);
        diary = TripPlanner.newDiary();
        new TripPlanner(monday, CLASS, diary).plan(2);
        story.say("Monday, after two calls: " + seats(monday));
        TripPlanner colleague = new TripPlanner(monday, CLASS, diary);
        story.say("Tuesday, a colleague reads the diary and carries on: " + (colleague.carryOn() ? "trip is on" : "trip is off"));
        story.say("seats taken: " + seats(monday) + ", nothing booked twice");

        story.moment("WHAT OTHERS CAN SEE");
        List<Booking> between = companies(20);
        new TripPlanner(between, CLASS, TripPlanner.newDiary()).plan(1);
        story.say("the bus is booked, the rest is not decided yet: " + seats(between));
        story.say("another class asks for the bus now: " + (between.get(0).book(CLASS) ? "yes" : "no room")
                + ", although this trip may be cancelled in a minute");
        return story.text();
    }

    private static List<Booking> companies(int lunchSeats) {
        return List.of(new Booking("bus", 50), new Booking("museum", 100), new Booking("restaurant", lunchSeats));
    }

    private static void tell(Story story, List<String> diary) {
        story.say(String.join(", ", diary));
    }

    private static String seats(List<Booking> companies) {
        return String.join(", ", companies.stream().map(company -> company.name() + " " + company.taken()).toList());
    }
}
