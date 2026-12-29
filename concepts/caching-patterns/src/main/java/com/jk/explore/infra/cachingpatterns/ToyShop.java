package com.jk.explore.infra.cachingpatterns;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.function.Function;

/** A toy shop with a small shelf next to the till, and a storeroom at the other end of a long corridor. */
public final class ToyShop {

    private ToyShop() {
    }

    public static void main(String[] args) throws Exception {
        System.out.print(run());
    }

    public static String run() throws Exception {
        Story story = new Story();
        Storeroom storeroom = new Storeroom();
        storeroom.setPrice("kite", 12);
        Shelf shelf = new Shelf();
        Till till = new Till(shelf, storeroom);
        storeroom.walks();

        story.moment("LOOK AT THE SHELF FIRST");
        for (int customer = 1; customer <= 3; customer++) {
            int price = till.price("kite");
            story.say("customer " + customer + ": the kite costs " + price + ", walks: " + storeroom.walks());
        }

        story.moment("THE PRICE CHANGES");
        storeroom.setPrice("kite", 15);
        story.say("the storeroom says 15, the shelf says " + till.price("kite") + "  <- OLD PRICE");
        shelf.remove("kite");
        story.say("take the tag off the shelf, ask again: " + till.price("kite"));
        storeroom.walks();

        story.moment("CHANGE BOTH TOGETHER");
        WriteThrough together = new WriteThrough(shelf, storeroom);
        for (int price = 16; price <= 20; price++) {
            together.setPrice("kite", price);
        }
        int walks = storeroom.walks();
        story.say("5 new prices, walks: " + walks + ", shelf " + shelf.read("kite") + ", storeroom " + storeroom.price("kite"));
        storeroom.walks();

        story.moment("WRITE NOW, WALK LATER");
        WriteBehind later = new WriteBehind(shelf, storeroom);
        for (int price = 21; price <= 25; price++) {
            later.setPrice("kite", price);
        }
        later.carryToTheStoreroom();
        walks = storeroom.walks();
        story.say("5 new prices, walks: " + walks + ", shelf " + shelf.read("kite") + ", storeroom " + storeroom.price("kite"));
        later.setPrice("kite", 30);
        later.powerCut();
        story.say("a new price of 30, then a power cut before the walk: the price is " + till.price("kite")
                + " again  <- LOST");
        storeroom.walks();

        story.moment("A HUNDRED PEOPLE, NO TAG");
        shelf.remove("kite");
        askAtOnce(100, till::price, "kite");
        walks = storeroom.walks();
        story.say("everybody sends a helper, more than one walk: " + (walks > 1));
        shelf.remove("kite");
        askAtOnce(100, till::priceOneWalk, "kite");
        story.say("one helper goes, the others wait, walks: " + storeroom.walks());

        story.moment("A TOY THAT DOES NOT EXIST");
        for (int i = 0; i < 20; i++) {
            till.price("dragon");
        }
        story.say("20 questions about a dragon, walks: " + storeroom.walks());
        for (int i = 0; i < 20; i++) {
            till.priceOrRemembered("dragon");
        }
        story.say("with a tag that says \"no such toy\", walks: " + storeroom.walks());

        story.moment("ALL TAGS TOO OLD AT ONCE");
        story.say("200 tags, all good for 60 minutes, busiest minute: " + busiestMinute(false) + " walks");
        story.say("each good for 50 to 69 minutes, busiest minute: " + busiestMinute(true) + " walks");
        return story.text();
    }

    /** Everybody starts in the same moment. */
    static List<Integer> askAtOnce(int people, Function<String, Integer> question, String toy) throws Exception {
        CountDownLatch start = new CountDownLatch(1);
        List<Future<Integer>> asked = new ArrayList<>();
        List<Integer> answers = new ArrayList<>();
        try (var crowd = Executors.newVirtualThreadPerTaskExecutor()) {
            for (int i = 0; i < people; i++) {
                asked.add(crowd.submit(() -> {
                    start.await();
                    return question.apply(toy);
                }));
            }
            start.countDown();
            for (Future<Integer> answer : asked) {
                answers.add(answer.get());
            }
        }
        return answers;
    }

    /** Puts up 200 tags, and counts in every minute how many of them have just become too old. */
    private static int busiestMinute(boolean spread) {
        Shelf shelf = new Shelf();
        for (int toy = 0; toy < 200; toy++) {
            shelf.put("toy" + toy, 10, spread ? 50 + toy % 20 : 60);
        }
        int busiest = 0;
        int before = 0;
        for (int minute = 1; minute <= 70; minute++) {
            shelf.minutesPass(1);
            int gone = 0;
            for (int toy = 0; toy < 200; toy++) {
                gone += shelf.read("toy" + toy) == null ? 1 : 0;
            }
            busiest = Math.max(busiest, gone - before);
            before = gone;
        }
        return busiest;
    }
}
