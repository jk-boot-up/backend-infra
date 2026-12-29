package com.jk.explore.infra.springbatch;

/** What one house has to pay. */
record Bill(int house, int cents) {

    private static final int LITRES_PER_CENT = 5;

    static Bill of(Reading reading) {
        return new Bill(reading.house(), reading.litres() / LITRES_PER_CENT);
    }
}
