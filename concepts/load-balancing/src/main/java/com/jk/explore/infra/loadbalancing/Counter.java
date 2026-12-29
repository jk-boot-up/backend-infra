package com.jk.explore.infra.loadbalancing;

import java.util.ArrayDeque;
import java.util.Deque;

/** One counter with a clerk and a line of people. Every person brings some minutes of work. */
final class Counter {

    private final String name;
    private final int speed;
    private final Deque<Integer> line = new ArrayDeque<>();
    private boolean open = true;
    private int served;

    /** Speed 2 means that this clerk needs half the time. */
    Counter(String name, int speed) {
        this.name = name;
        this.speed = speed;
    }

    /** Somebody joins the line. Returns how many minutes they have to wait before it is their turn. */
    int join(int minutesOfWork) {
        int before = line.stream().mapToInt(Integer::intValue).sum();
        line.add(minutesOfWork);
        served++;
        return Math.ceilDiv(before, speed);
    }

    void workOneMinute() {
        for (int i = 0; i < speed && !line.isEmpty(); i++) {
            int left = line.poll() - 1;
            if (left > 0) {
                line.addFirst(left);
            }
        }
    }

    void close() {
        open = false;
    }

    boolean isOpen() {
        return open;
    }

    int people() {
        return line.size();
    }

    int speed() {
        return speed;
    }

    int served() {
        return served;
    }

    String name() {
        return name;
    }
}
