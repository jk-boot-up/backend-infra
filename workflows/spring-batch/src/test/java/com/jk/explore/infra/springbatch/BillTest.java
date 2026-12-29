package com.jk.explore.infra.springbatch;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class BillTest {

    @Test
    void aBillComesFromAReading() {
        assertEquals(new Bill(7, 700), Bill.of(Reading.parse("7;3500")));
    }

    @Test
    void aSmudgedLineIsNotGuessed() {
        assertThrows(Reading.Unreadable.class, () -> Reading.parse("7;~~~"));
    }

    @Test
    void theFileHasExactlyAsManySmudgedLinesAsAskedFor(@TempDir Path folder) throws Exception {
        Path file = folder.resolve("readings.csv");
        WaterBills.write(file, 1000, 3);
        assertEquals(3, Files.readAllLines(file).stream().filter(line -> line.endsWith("~~~")).count());
    }
}
