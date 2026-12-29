package com.jk.explore.infra.consistenthashing;

import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.function.Function;
import java.util.stream.IntStream;

/** Food trucks round a lake. Each guest has a favourite truck that already knows the order, so nobody likes to change. */
public final class FoodTrucks {

    private static final List<String> TRUCKS = List.of("Noodles", "Tacos", "Waffles", "Soup");

    private FoodTrucks() {
    }

    public static void main(String[] args) {
        System.out.print(run());
    }

    public static String run() {
        Story story = new Story();
        List<String> guests = IntStream.rangeClosed(1, 10_000).mapToObj(i -> "guest-" + i).toList();

        story.moment("COUNTING OFF");
        Function<String, String> four = guest -> TRUCKS.get(Lake.place(guest) % 4);
        Function<String, String> three = guest -> TRUCKS.get(Lake.place(guest) % 3);
        story.say("4 trucks: " + shares(guests, four));
        story.say("Soup leaves, everybody counts again by 3: " + moved(guests, four, three)
                + " of 10000 guests change truck");
        story.say("guests who really had to: " + shares(guests, four).get("Soup"));

        story.moment("A PATH ROUND THE LAKE");
        Lake lake = new Lake();
        TRUCKS.forEach(truck -> lake.add(truck, 1));
        for (String guest : List.of("guest-1", "guest-2", "guest-3")) {
            story.say(guest + " starts at step " + Lake.place(guest) / 1000 + " of 360 and walks to " + lake.truckFor(guest));
        }

        story.moment("UNEQUAL SHARES");
        story.say("1 flag for each truck: " + shares(guests, lake::truckFor));

        story.moment("MANY FLAGS");
        Lake fair = new Lake();
        TRUCKS.forEach(truck -> fair.add(truck, 200));
        story.say("200 flags for each truck: " + shares(guests, fair::truckFor));

        story.moment("A TRUCK LEAVES");
        Map<String, String> before = favourites(guests, fair);
        int soupGuests = shares(guests, fair::truckFor).get("Soup");
        fair.remove("Soup");
        story.say("Soup had " + soupGuests + " guests, guests who change truck: "
                + moved(guests, before::get, fair::truckFor));
        story.say("they spread out: " + shares(guests, fair::truckFor));

        story.moment("A NEW TRUCK");
        Map<String, String> beforeCurry = favourites(guests, fair);
        fair.add("Curry", 200);
        int changed = moved(guests, beforeCurry::get, fair::truckFor);
        story.say("Curry arrives, guests who change truck: " + changed);
        story.say("all of them go to Curry: " + (changed == shares(guests, fair::truckFor).get("Curry")));

        story.moment("A BIGGER TRUCK");
        Lake big = new Lake();
        big.add("Noodles", 400);
        big.add("Tacos", 200);
        big.add("Waffles", 200);
        story.say("Noodles has 2 cooks and puts up 400 flags: " + shares(guests, big::truckFor));
        return story.text();
    }

    private static Map<String, String> favourites(List<String> guests, Lake lake) {
        Map<String, String> favourites = new TreeMap<>();
        guests.forEach(guest -> favourites.put(guest, lake.truckFor(guest)));
        return favourites;
    }

    static Map<String, Integer> shares(List<String> guests, Function<String, String> rule) {
        Map<String, Integer> shares = new TreeMap<>();
        guests.forEach(guest -> shares.merge(rule.apply(guest), 1, Integer::sum));
        return shares;
    }

    static int moved(List<String> guests, Function<String, String> before, Function<String, String> after) {
        return (int) guests.stream().filter(guest -> !before.apply(guest).equals(after.apply(guest))).count();
    }
}
