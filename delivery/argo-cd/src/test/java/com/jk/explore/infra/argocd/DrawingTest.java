package com.jk.explore.infra.argocd;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

class DrawingTest {

    @Test
    void aPropIsOneSmallObject() {
        assertEquals("{\"apiVersion\":\"v1\",\"kind\":\"ConfigMap\",\"metadata\":{\"name\":\"chair\"},\"data\":{\"colour\":\"red\"}}",
                Theatre.object("chair", "red"));
    }

    @Test
    void waitingStopsAtOnceWhenTheQuestionItselfFails() {
        assertThrows(IllegalStateException.class, () -> Theatre.waitUntil(() -> {
            throw new IllegalStateException("the cluster is gone");
        }, () -> "nothing"));
    }
}
