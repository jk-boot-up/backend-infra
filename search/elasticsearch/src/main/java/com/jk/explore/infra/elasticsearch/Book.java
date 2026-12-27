package com.jk.explore.infra.elasticsearch;

/** One book in the shop. */
public record Book(String title, String about, String kind, int price) {
}
