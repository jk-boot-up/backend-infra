package com.jk.explore.infra.idempotency;

import java.util.function.Supplier;

/** A connection that sometimes breaks. The caller cannot tell whether the question or the answer was lost. */
final class BadLine {

    enum Breaks { BEFORE_THE_BANK, AFTER_THE_BANK, NEVER }

    private BadLine() {
    }

    /** Returns the answer, or null when the line went dead. */
    static String call(Breaks breaks, Supplier<String> bank) {
        if (breaks == Breaks.BEFORE_THE_BANK) {
            return null;
        }
        String answer = bank.get();
        return breaks == Breaks.AFTER_THE_BANK ? null : answer;
    }

    /** Calls again, with the very same request, until an answer arrives. */
    static String callUntilAnswered(Supplier<String> bank, Breaks... line) {
        for (Breaks breaks : line) {
            String answer = call(breaks, bank);
            if (answer != null) {
                return answer;
            }
        }
        return "no answer";
    }
}
