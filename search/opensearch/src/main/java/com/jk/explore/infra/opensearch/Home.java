package com.jk.explore.infra.opensearch;

/** One holiday home, with its place on the map. */
public record Home(String name, String text, String town, boolean pool, int price, double rating, Place place) {

    public record Place(double lat, double lon) {
    }
}
