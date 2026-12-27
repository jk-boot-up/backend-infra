package com.jk.explore.infra.hazelcast;

import com.hazelcast.map.EntryProcessor;
import java.io.Serial;
import java.util.Map;

/** Looks and books in one step, on the member that owns the taxi. */
public final class BookIfFree implements EntryProcessor<String, Taxi, Boolean> {

    @Serial
    private static final long serialVersionUID = 1L;

    private final String customer;

    public BookIfFree(String customer) {
        this.customer = customer;
    }

    @Override
    public Boolean process(Map.Entry<String, Taxi> entry) {
        Taxi taxi = entry.getValue();
        if (!taxi.isFree()) {
            return false;
        }
        entry.setValue(new Taxi(taxi.area(), customer));
        return true;
    }
}
