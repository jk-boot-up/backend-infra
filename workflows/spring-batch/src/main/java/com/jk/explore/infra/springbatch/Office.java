package com.jk.explore.infra.springbatch;

import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import org.springframework.batch.infrastructure.item.Chunk;
import org.springframework.batch.infrastructure.item.ItemWriter;
import org.springframework.dao.TransientDataAccessResourceException;
import org.springframework.jdbc.core.JdbcTemplate;

/** Writes one pile of bills into the database. The story can cut the power, or make the pen fail for a moment. */
final class Office implements ItemWriter<Bill> {

    static final class PowerCut extends RuntimeException {
        private static final long serialVersionUID = 1L;
    }

    private final JdbcTemplate database;
    private final AtomicInteger piles = new AtomicInteger();
    private int powerFailsAtHouse;
    private int penFails;

    Office(JdbcTemplate database) {
        this.database = database;
    }

    @Override
    public void write(Chunk<? extends Bill> pile) {
        if (penFails > 0) {
            penFails--;
            throw new TransientDataAccessResourceException("the pen is empty for a moment");
        }
        for (Bill bill : pile) {
            if (bill.house() == powerFailsAtHouse) {
                powerFailsAtHouse = 0;
                throw new PowerCut();
            }
            database.update("insert into bill (house, cents) values (?, ?)", bill.house(), bill.cents());
        }
        piles.incrementAndGet();
    }

    void powerFailsAtHouse(int house) {
        powerFailsAtHouse = house;
    }

    void penFails(int times) {
        penFails = times;
    }

    int piles() {
        return piles.getAndSet(0);
    }

    int bills() {
        List<Integer> count = database.queryForList("select count(*) from bill", Integer.class);
        return count.getFirst();
    }

    void emptyTheCabinet() {
        database.update("delete from bill");
    }
}
