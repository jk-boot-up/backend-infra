package com.jk.explore.infra.graphql;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;

/** The park's own records. Counts how often somebody opens the ranger cabinet. */
final class ParkOffice {

    record Trail(String name, int kilometres, String description, String rangerId, List<Animal> animals) {
    }

    record Ranger(String id, String name, String phone) {
    }

    record Animal(String name, int seen) {
    }

    private final Map<String, Trail> trails = new LinkedHashMap<>();
    private final Map<String, Ranger> rangers = new LinkedHashMap<>();
    private final AtomicInteger cabinetOpened = new AtomicInteger();

    ParkOffice() {
        rangers.put("r1", new Ranger("r1", "Nora", "555-01"));
        rangers.put("r2", new Ranger("r2", "Tom", "555-02"));
        add("Otter River", 4, "r1", new Animal("otter", 3), new Animal("heron", 8));
        add("Fox Hill", 7, "r2", new Animal("fox", 2));
        for (int i = 1; i <= 8; i++) {
            add("Forest Path " + i, i, i % 2 == 0 ? "r1" : "r2");
        }
    }

    private void add(String name, int kilometres, String ranger, Animal... animals) {
        trails.put(name, new Trail(name, kilometres, "A quiet walk. ".repeat(20).strip(), ranger, new ArrayList<>(List.of(animals))));
    }

    Trail trail(String name) {
        return trails.get(name);
    }

    List<Trail> trails() {
        return List.copyOf(trails.values());
    }

    List<Trail> trailsOf(String ranger) {
        return trails.values().stream().filter(trail -> trail.rangerId().equals(ranger)).toList();
    }

    Ranger ranger(String id) {
        cabinetOpened.incrementAndGet();
        return rangers.get(id);
    }

    /** Several rangers in one go. */
    List<Ranger> rangers(List<String> ids) {
        cabinetOpened.incrementAndGet();
        return ids.stream().map(rangers::get).toList();
    }

    Trail sighting(String trailName, String animal) {
        Trail trail = trails.get(trailName);
        if (trail == null) {
            return null;
        }
        List<Animal> animals = trail.animals();
        for (int i = 0; i < animals.size(); i++) {
            if (animals.get(i).name().equals(animal)) {
                animals.set(i, new Animal(animal, animals.get(i).seen() + 1));
                return trail;
            }
        }
        animals.add(new Animal(animal, 1));
        return trail;
    }

    int cabinetOpened() {
        return cabinetOpened.getAndSet(0);
    }
}
