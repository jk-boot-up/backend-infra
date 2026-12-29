package com.jk.explore.infra.sharding;

/** Numbers handed out by one office. With the office in front, two offices can never hand out the same one. */
final class Numbers {

    private final String prefix;
    private int last;

    Numbers(String prefix) {
        this.prefix = prefix;
    }

    String next() {
        return prefix + ++last;
    }
}
