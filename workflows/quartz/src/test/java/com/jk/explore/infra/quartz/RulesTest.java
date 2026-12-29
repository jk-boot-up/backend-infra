package com.jk.explore.infra.quartz;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Date;
import org.junit.jupiter.api.Test;
import org.quartz.CronExpression;
import org.quartz.JobBuilder;
import org.quartz.JobKey;
import org.quartz.Scheduler;

class RulesTest {

    @Test
    void aRuleThatMakesNoSenseIsNotAccepted() {
        assertFalse(CronExpression.isValidExpression("every sunday"));
        assertTrue(CronExpression.isValidExpression("0 0 9 ? * SUN"));
    }

    @Test
    void everyFullHourIsReallyOneHourApart() throws Exception {
        CronExpression hourly = new CronExpression("0 0 * * * ?");
        Date first = hourly.getNextValidTimeAfter(new Date(0));
        assertEquals(3_600_000, hourly.getNextValidTimeAfter(first).getTime() - first.getTime());
    }

    @Test
    void whatIsOnlyInTheHeadIsForgotten() throws Exception {
        Scheduler before = Towers.inTheHead("forgetful");
        before.addJob(JobBuilder.newJob(Ring.class).withIdentity("bell").storeDurably().build(), true);
        before.shutdown();
        Scheduler after = Towers.inTheHead("forgetful");
        assertFalse(after.checkExists(new JobKey("bell")));
        after.shutdown();
    }
}
