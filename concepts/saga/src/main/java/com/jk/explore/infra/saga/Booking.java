package com.jk.explore.infra.saga;

/** One company with its own booking system: a bus company, a museum, a restaurant. */
final class Booking {

    private final String name;
    private final int seats;
    private int taken;
    private int phoneBusy;

    Booking(String name, int seats) {
        this.name = name;
        this.seats = seats;
    }

    boolean book(int people) {
        if (taken + people > seats) {
            return false;
        }
        taken += people;
        return true;
    }

    /** Returns false when nobody picks up the phone. Then nothing has changed. */
    boolean cancel(int people) {
        if (phoneBusy > 0) {
            phoneBusy--;
            return false;
        }
        taken -= people;
        return true;
    }

    /** The next few cancellations will not get through. */
    void phoneIsBusy(int times) {
        phoneBusy = times;
    }

    String name() {
        return name;
    }

    int taken() {
        return taken;
    }
}
