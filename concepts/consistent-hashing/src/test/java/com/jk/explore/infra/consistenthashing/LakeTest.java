package com.jk.explore.infra.consistenthashing;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import org.junit.jupiter.api.Test;

class LakeTest {

    private final List<String> guests = IntStream.range(0, 3000).mapToObj(i -> "g" + i).toList();
    private final Lake lake = new Lake();

    private Map<String, String> now() {
        return guests.stream().collect(Collectors.toMap(Function.identity(), lake::truckFor));
    }

    @Test
    void whenATruckLeavesOnlyItsOwnGuestsMove() {
        List.of("A", "B", "C").forEach(truck -> lake.add(truck, 50));
        Map<String, String> before = now();
        lake.remove("B");
        now().forEach((guest, truck) -> assertTrue(before.get(guest).equals("B") || before.get(guest).equals(truck)));
    }

    @Test
    void leavingAndComingBackRestoresEverything() {
        List.of("A", "B", "C").forEach(truck -> lake.add(truck, 50));
        Map<String, String> before = now();
        lake.remove("B");
        lake.add("B", 50);
        assertEquals(before, now());
    }

    @Test
    void afterTheLastFlagThePathBeginsAgain() {
        lake.add("A", 1);
        guests.forEach(guest -> assertEquals("A", lake.truckFor(guest)));
    }
}
