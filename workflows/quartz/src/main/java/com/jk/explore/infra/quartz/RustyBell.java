package com.jk.explore.infra.quartz;

import org.quartz.Job;
import org.quartz.JobExecutionContext;
import org.quartz.JobExecutionException;

/** Fails at first. It may ask to be started again at once, but it has to know when to stop. */
public final class RustyBell implements Job {

    @Override
    public void execute(JobExecutionContext context) throws JobExecutionException {
        if (context.getRefireCount() < 2) {
            JobExecutionException stuck = new JobExecutionException("the rope is stuck");
            stuck.setRefireImmediately(true);
            throw stuck;
        }
        Ring.HEARD.add("rang on try number " + (context.getRefireCount() + 1));
    }
}
