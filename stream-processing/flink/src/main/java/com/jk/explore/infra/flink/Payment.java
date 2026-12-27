package com.jk.explore.infra.flink;

/** One card payment. Seconds are counted from midnight. */
public record Payment(String card, int amount, long second) {
}
