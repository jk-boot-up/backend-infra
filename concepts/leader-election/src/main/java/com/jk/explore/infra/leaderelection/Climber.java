package com.jk.explore.infra.leaderelection;

/** One climber. Remembers the highest round of voting, and gives only one vote in each round. */
final class Climber {

    private final String name;
    private int round;
    private String votedFor;
    private boolean guide;

    Climber(String name) {
        this.name = name;
    }

    /** Raises a hand: a new round begins, and the first vote is one's own. */
    int raiseHand() {
        round++;
        votedFor = name;
        guide = false;
        return round;
    }

    /** One vote in each round, for whoever asks first. An older round gets no vote. */
    boolean vote(String candidate, int candidatesRound) {
        if (candidatesRound < round) {
            return false;
        }
        if (candidatesRound > round) {
            hearOfRound(candidatesRound);
        }
        if (votedFor == null) {
            votedFor = candidate;
        }
        return votedFor.equals(candidate);
    }

    /** Somebody knows a newer round: whoever led in an older one steps down. */
    void hearOfRound(int newer) {
        if (newer > round) {
            round = newer;
            votedFor = null;
            guide = false;
        }
    }

    void becomeGuide() {
        guide = true;
    }

    boolean isGuide() {
        return guide;
    }

    int round() {
        return round;
    }

    String name() {
        return name;
    }
}
