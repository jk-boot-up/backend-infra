package com.jk.explore.infra.transactions;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

/** A beekeeper's little shop: honey, candles, one cash box, and two sellers who work at the same time. */
public final class HoneyShop {

    private static final int SEES_EVERYTHING = Connection.TRANSACTION_READ_UNCOMMITTED;
    private static final int SEES_FINISHED_WORK = Connection.TRANSACTION_READ_COMMITTED;
    private static final int SEES_ONE_MOMENT = Connection.TRANSACTION_REPEATABLE_READ;

    private HoneyShop() {
    }

    public static void main(String[] args) throws Exception {
        System.out.print(run());
    }

    public static String run() throws Exception {
        Story story = new Story();
        bothOrNeither(story);
        halfDoneWork(story);
        twoAnswers(story);
        lastWriter(story);
        dogs(story);
        waitingForEachOther(story);
        return story.text();
    }

    private static void bothOrNeither(Story story) throws SQLException {
        story.moment("BOTH OR NEITHER");
        Till.open("a");
        try (Till rosa = new Till("a", SEES_FINISHED_WORK)) {
            rosa.change("update cash set euros = euros + 60");
            try {
                rosa.change("update shelf set pieces = pieces - 6 where thing = 'honey'");
            } catch (SQLException notEnough) {
                rosa.rollback();
                story.say("6 jars are wanted, 5 are there: the shelf says no, so the money goes back too");
            }
            story.say("honey " + rosa.honey() + ", cash " + rosa.ask("select euros from cash"));
        }
    }

    private static void halfDoneWork(Story story) throws SQLException {
        story.moment("HALF-DONE WORK");
        Till.open("b");
        try (Till rosa = new Till("b", SEES_FINISHED_WORK); Till curious = new Till("b", SEES_EVERYTHING);
                Till tom = new Till("b", SEES_FINISHED_WORK)) {
            rosa.change("update shelf set pieces = 0 where thing = 'honey'");
            story.say("Rosa has 5 jars in her hands, but nobody has paid yet");
            story.say("a seller who sees everything: " + curious.honey() + ", a seller who sees finished work: " + tom.honey());
            rosa.rollback();
            story.say("the customer changes his mind, honey on the shelf: " + tom.honey());
        }
    }

    private static void twoAnswers(Story story) throws SQLException {
        story.moment("THE SAME QUESTION, TWO ANSWERS");
        for (int level : new int[] {SEES_FINISHED_WORK, SEES_ONE_MOMENT}) {
            Till.open("c" + level);
            try (Till counting = new Till("c" + level, level); Till rosa = new Till("c" + level, SEES_FINISHED_WORK)) {
                int before = counting.honey();
                rosa.change("update shelf set pieces = pieces - 2 where thing = 'honey'");
                rosa.commit();
                story.say((level == SEES_ONE_MOMENT ? "one frozen moment:     " : "always the newest:     ")
                        + "Tom counts " + before + ", Rosa sells 2, Tom counts " + counting.honey());
            }
        }
    }

    private static void lastWriter(Story story) throws SQLException {
        story.moment("THE LAST ONE WRITES OVER IT");
        Till.open("d");
        try (Till rosa = new Till("d", SEES_FINISHED_WORK); Till tom = new Till("d", SEES_FINISHED_WORK)) {
            int rosaSaw = rosa.honey();
            int tomSaw = tom.honey();
            rosa.change("update shelf set pieces = ? where thing = 'honey'", rosaSaw - 2);
            rosa.commit();
            tom.change("update shelf set pieces = ? where thing = 'honey'", tomSaw - 1);
            tom.commit();
            story.say("both read 5, Rosa sells 2, Tom sells 1, the database says: " + rosa.honey() + "  <- WRONG");
        }
        Till.open("e");
        try (Till rosa = new Till("e", SEES_FINISHED_WORK); Till tom = new Till("e", SEES_FINISHED_WORK)) {
            String careful = "update shelf set pieces = ?, version = version + 1 where thing = 'honey' and version = ?";
            int rosaSaw = rosa.honey();
            int tomSaw = tom.honey();
            rosa.change(careful, rosaSaw - 2, 1);
            rosa.commit();
            story.say("Tom may only write if nobody was faster, rows changed: " + tom.change(careful, tomSaw - 1, 1));
            tom.change(careful, tom.honey() - 1, 2);
            tom.commit();
            story.say("he reads again and tries again, the database says: " + tom.honey());
        }
    }

    private static void dogs(Story story) throws SQLException {
        story.moment("ONE DOG MUST STAY AWAKE");
        String awake = "select count(*) from dog where awake";
        String sleep = "update dog set awake = false where name = ?";
        Till.open("f");
        try (Till bello = new Till("f", SEES_ONE_MOMENT); Till luna = new Till("f", SEES_ONE_MOMENT)) {
            int belloSees = bello.ask(awake);
            int lunaSees = luna.ask(awake);
            bello.change(sleep, "Bello");
            luna.change(sleep, "Luna");
            bello.commit();
            luna.commit();
            story.say("Bello sees " + belloSees + " awake and lies down, Luna sees " + lunaSees + " awake and lies down");
            story.say("awake now: " + luna.ask(awake) + "  <- NOBODY GUARDS THE BEES");
        }
        Till.open("g");
        try (Till bello = new Till("g", SEES_FINISHED_WORK); Till luna = new Till("g", SEES_FINISHED_WORK)) {
            String hold = "select name from dog order by name for update";
            bello.hold(hold);
            boolean mustWait = !luna.canHold(hold);
            bello.change(sleep, "Bello");
            bello.commit();
            luna.hold(hold);
            story.say("Bello holds the list while he decides, Luna has to wait: " + mustWait);
            story.say("then Luna sees " + luna.ask(awake) + " awake, and stays awake");
        }
    }

    private static void waitingForEachOther(Story story) throws Exception {
        story.moment("EACH WAITS FOR THE OTHER");
        Till.open("h");
        int again = new TwoSellers("h").sell(List.of("honey", "candles"), List.of("candles", "honey"));
        try (Till till = new Till("h", SEES_FINISHED_WORK)) {
            story.say("Rosa holds honey and wants candles, Tom holds candles and wants honey");
            story.say("the database sends one of them back to begin again: " + (again >= 1) + ", honey left: " + till.honey());
        }
        Till.open("i");
        again = new TwoSellers("i").sell(List.of("honey", "candles"), List.of("honey", "candles"));
        try (Till till = new Till("i", SEES_FINISHED_WORK)) {
            story.say("both take the honey first, sent back: " + again + ", honey left: " + till.honey());
        }
    }
}
