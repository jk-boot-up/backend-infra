package com.jk.explore.infra.oauth2;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/** The photos themselves. The album knows no passwords, it only looks at tokens. */
final class Album {

    private final Gatekeeper gatekeeper;
    private final Map<String, List<String>> photos = Map.of("Olga", new ArrayList<>(List.of("beach", "cake", "dog")));

    Album(Gatekeeper gatekeeper) {
        this.gatekeeper = gatekeeper;
    }

    String show(String token, int now) {
        return gatekeeper.look(token, now)
                .filter(access -> access.allowed().contains("photos.read"))
                .map(access -> photos.get(access.owner()).toString())
                .orElse("no");
    }

    String delete(String photo, String token, int now) {
        return gatekeeper.look(token, now)
                .filter(access -> access.allowed().contains("photos.delete"))
                .map(access -> photos.get(access.owner()).remove(photo) ? "deleted" : "not there")
                .orElse("no");
    }
}
