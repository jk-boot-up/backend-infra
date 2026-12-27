package com.jk.explore.infra.hazelcast;

import java.io.Serial;
import java.io.Serializable;

/** One taxi on the shared board. */
public record Taxi(String area, String customer) implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    public boolean isFree() {
        return customer.isEmpty();
    }
}
