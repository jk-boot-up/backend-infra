package com.jk.explore.infra.temporal;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/** The bench in the workshop. Writes down everything that was really done here, and sometimes has no glue. */
final class OldBench implements Bench {

    private final List<String> done = new CopyOnWriteArrayList<>();
    private volatile int daysWithoutGlue;

    @Override
    public void takeApart(String violin) {
        done.add("take apart");
    }

    @Override
    public void orderStrings(String violin) {
        done.add("order strings");
    }

    @Override
    public void cancelStrings(String violin) {
        done.add("cancel strings");
    }

    @Override
    public void glue(String violin) {
        if (daysWithoutGlue > 0) {
            daysWithoutGlue--;
            done.add("no glue");
            throw new IllegalStateException("the glue shop is closed");
        }
        done.add("glue");
    }

    void noGlueFor(int tries) {
        daysWithoutGlue = tries;
    }

    List<String> done() {
        return List.copyOf(done);
    }
}
