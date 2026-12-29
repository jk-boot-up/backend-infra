package com.jk.explore.infra.idempotency;

import java.util.HashMap;
import java.util.Map;

/** Moves pocket money. Every slip has a number, and the bank remembers what it answered to each number. */
final class Bank {

    /** What was asked, what was answered, and when. */
    private record Done(String request, String answer, long at) {
    }

    private final Map<String, Integer> piggyBanks = new HashMap<>();
    private final Map<String, Done> slips = new HashMap<>();
    private final long rememberFor;
    private long now;

    Bank(long rememberFor) {
        this.rememberFor = rememberFor;
    }

    /** Every call adds money, also when it is the same call again. */
    synchronized String send(String child, int coins) {
        piggyBanks.merge(child, coins, Integer::sum);
        return "sent " + coins + " coins";
    }

    /** The number is written down in the same step as the money moves. A known number only gets the old answer. */
    synchronized String send(String slip, String child, int coins) {
        String request = child + ":" + coins;
        Done done = slips.get(slip);
        if (done != null && now - done.at() < rememberFor) {
            return done.request().equals(request) ? done.answer() : "refused, this number was used for something else";
        }
        String answer = send(child, coins);
        slips.put(slip, new Done(request, answer, now));
        return answer;
    }

    /** Saying it twice changes nothing: the result is the same. No number is needed. */
    synchronized void setMonthlyAmount(String child, int coins) {
        piggyBanks.put(child + "/monthly", coins);
    }

    synchronized int coins(String child) {
        return piggyBanks.getOrDefault(child, 0);
    }

    synchronized int monthlyAmount(String child) {
        return piggyBanks.getOrDefault(child + "/monthly", 0);
    }

    synchronized void hoursPass(long hours) {
        now += hours;
        slips.values().removeIf(done -> now - done.at() >= rememberFor);
    }
}
