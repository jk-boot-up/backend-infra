package com.jk.explore.infra.quartz;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.atomic.AtomicInteger;
import org.quartz.DisallowConcurrentExecution;
import org.quartz.Job;
import org.quartz.JobExecutionContext;
import org.quartz.JobExecutionException;

/** Slow work. The annotation says that nobody else may wind the clock at the same time. */
@DisallowConcurrentExecution
public final class WindTheClock implements Job {

    static final AtomicInteger NOW_WINDING = new AtomicInteger();
    static final AtomicInteger MOST_AT_ONCE = new AtomicInteger();
    static volatile CountDownLatch done = new CountDownLatch(4);

    @Override
    public void execute(JobExecutionContext context) throws JobExecutionException {
        MOST_AT_ONCE.accumulateAndGet(NOW_WINDING.incrementAndGet(), Math::max);
        try {
            Thread.sleep(60);
        } catch (InterruptedException e) {
            throw new JobExecutionException(e);
        } finally {
            NOW_WINDING.decrementAndGet();
            done.countDown();
        }
    }
}
