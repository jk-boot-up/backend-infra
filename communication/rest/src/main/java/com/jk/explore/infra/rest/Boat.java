package com.jk.explore.infra.rest;

/** One boat, as it travels over the wire. The version grows with every change. */
record Boat(int id, String name, int seats, int version) {
}
