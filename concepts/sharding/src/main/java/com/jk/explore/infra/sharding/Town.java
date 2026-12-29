package com.jk.explore.infra.sharding;

import java.util.ArrayList;
import java.util.List;

/** Several post offices and one rule. This is what a router or a clever client does. */
final class Town {

    private final Rule rule;
    private final List<PostOffice> offices = new ArrayList<>();

    Town(int offices, int roomEach, Rule rule) {
        this.rule = rule;
        for (int i = 0; i < offices; i++) {
            this.offices.add(new PostOffice(roomEach));
        }
    }

    boolean store(String family, int parcels) {
        return offices.get(rule.officeOf(family)).store(family, parcels);
    }

    int officeOf(String family) {
        return rule.officeOf(family);
    }

    /** One question about one family: only one office is asked. */
    int parcelsOf(String family) {
        return offices.get(rule.officeOf(family)).parcelsOf(family);
    }

    /** A question about everybody: every office has to answer. */
    List<Integer> askEveryOffice() {
        return offices.stream().map(PostOffice::allParcels).toList();
    }

    List<Integer> familiesPerOffice() {
        return offices.stream().map(PostOffice::families).toList();
    }

    List<Integer> visitsPerOffice() {
        return offices.stream().map(PostOffice::visits).toList();
    }
}
