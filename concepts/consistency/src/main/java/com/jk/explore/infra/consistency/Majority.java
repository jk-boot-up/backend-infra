package com.jk.explore.infra.consistency;

import java.util.ArrayList;
import java.util.List;

/** Several boards. A change is written on some of them, and a question is asked at some of them. */
final class Majority {

    private Majority() {
    }

    /** Tries every possible choice of boards, and counts how often the newest notice is missed. */
    static int missed(int boards, int writeTo, int readFrom) {
        int missed = 0;
        for (List<Integer> written : choices(boards, writeTo)) {
            for (List<Integer> asked : choices(boards, readFrom)) {
                List<Board> all = new ArrayList<>();
                for (int i = 0; i < boards; i++) {
                    all.add(new Board());
                }
                written.forEach(i -> all.get(i).write(new Notice("8 o'clock", 1)));
                Notice answer = asked.stream().map(i -> all.get(i).read()).reduce(Notice::later).orElseThrow();
                missed += answer.time() == 1 ? 0 : 1;
            }
        }
        return missed;
    }

    static List<List<Integer>> choices(int from, int howMany) {
        List<List<Integer>> result = new ArrayList<>();
        for (int bits = 0; bits < 1 << from; bits++) {
            if (Integer.bitCount(bits) == howMany) {
                List<Integer> choice = new ArrayList<>();
                for (int i = 0; i < from; i++) {
                    if ((bits & 1 << i) != 0) {
                        choice.add(i);
                    }
                }
                result.add(choice);
            }
        }
        return result;
    }
}
