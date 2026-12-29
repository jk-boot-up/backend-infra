package com.jk.explore.infra.quartz;

import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;
import org.quartz.Job;
import org.quartz.JobExecutionContext;

/** The work itself: ring the bell. Quartz makes a new Ring each time, and gives it what it needs to know. */
public final class Ring implements Job {

    /** Everybody in the village can hear the bell. */
    static final BlockingQueue<String> HEARD = new LinkedBlockingQueue<>();

    @Override
    public void execute(JobExecutionContext context) {
        HEARD.add(context.getMergedJobDataMap().getString("bell"));
    }

    static String nextBell() throws InterruptedException {
        String bell = HEARD.poll(20, TimeUnit.SECONDS);
        if (bell == null) {
            throw new IllegalStateException("the bell stayed silent");
        }
        return bell;
    }
}
