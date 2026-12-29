package com.jk.explore.infra.deadletterqueues;

/** A toy that somebody has sent in, and what is wrong with it. */
record Toy(String name, Trouble trouble) {

    enum Trouble {
        /** Can be repaired right away. */
        NONE,
        /** The glue is empty just now. A little later, there is new glue. */
        NO_GLUE_YET,
        /** The parcel has no address. That will not get better by waiting. */
        NO_ADDRESS
    }
}
