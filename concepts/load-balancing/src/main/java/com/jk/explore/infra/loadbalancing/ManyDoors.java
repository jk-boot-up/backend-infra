package com.jk.explore.infra.loadbalancing;

import java.util.Arrays;
import java.util.Random;

/** A large hall with many doors. All doormen look at one board, and it is a minute old. Thirty people come in. */
final class ManyDoors {

    private static final int[] BOARD = {5, 1, 6, 4, 7, 3, 5, 6, 4, 5};
    private static final int PEOPLE = 30;

    private ManyDoors() {
    }

    /** Everybody goes where the board shows the shortest line. Returns the most people who ran to one counter. */
    static int everybodyToTheShortest() {
        int[] sent = new int[BOARD.length];
        for (int i = 0; i < PEOPLE; i++) {
            int best = 0;
            for (int c = 1; c < BOARD.length; c++) {
                best = BOARD[c] < BOARD[best] ? c : best;
            }
            sent[best]++;
        }
        return Arrays.stream(sent).max().orElseThrow();
    }

    /** Each doorman picks two counters by chance, and takes the shorter one of these two. */
    static int theBetterOfTwo(Random chance) {
        int[] sent = new int[BOARD.length];
        for (int i = 0; i < PEOPLE; i++) {
            int one = chance.nextInt(BOARD.length);
            int two = chance.nextInt(BOARD.length);
            sent[BOARD[one] <= BOARD[two] ? one : two]++;
        }
        return Arrays.stream(sent).max().orElseThrow();
    }
}
