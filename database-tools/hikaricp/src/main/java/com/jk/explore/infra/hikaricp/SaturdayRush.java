package com.jk.explore.infra.hikaricp;

/** Many guests at once, minute by minute. It shows why more boats do not help when there is only one landing stage. */
final class SaturdayRush {

    /** So many boats can really be handled at the same time: the processors and disks of the database. */
    private static final int LANDING_PLACES = 4;

    private SaturdayRush() {
    }

    /**
     * How many minutes until everybody has had a trip of twelve minutes of work. When more boats are out than there are
     * landing places, they get into each other's way, and each boat beyond that costs all of them a little time.
     */
    static int minutes(int guests, int boats) {
        int atOnce = Math.min(boats, LANDING_PLACES);
        int inTheWay = Math.max(0, boats - LANDING_PLACES);
        double workEachMinute = atOnce / (1 + inTheWay * 0.02);
        return (int) Math.ceil(guests * 12 / workEachMinute);
    }
}
