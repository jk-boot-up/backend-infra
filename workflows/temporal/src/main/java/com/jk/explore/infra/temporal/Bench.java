package com.jk.explore.infra.temporal;

import io.temporal.activity.ActivityInterface;

/** Everything that touches the real world: it can fail, and it is worth remembering when it worked. */
@ActivityInterface
public interface Bench {

    void takeApart(String violin);

    void orderStrings(String violin);

    void cancelStrings(String violin);

    void glue(String violin);
}
