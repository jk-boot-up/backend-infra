package com.jk.explore.infra.ratelimiting;

/** Decides whether somebody may slide now. The time is given from outside, in milliseconds. */
@FunctionalInterface
interface Guard {

    boolean mayPass(long now);
}
