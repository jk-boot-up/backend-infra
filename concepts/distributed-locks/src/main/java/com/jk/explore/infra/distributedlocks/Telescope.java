package com.jk.explore.infra.distributedlocks;

/** There is only one. It looks wherever the last person turned it. */
final class Telescope {

    private String target = "nothing";
    private int highestNumber;

    void turnTo(String star) {
        target = star;
    }

    /** Remembers the highest key number it has seen, and refuses everything older. */
    boolean turnTo(String star, KeyHook.Key key) {
        if (key.number() < highestNumber) {
            return false;
        }
        highestNumber = key.number();
        target = star;
        return true;
    }

    String photo() {
        return target;
    }
}
