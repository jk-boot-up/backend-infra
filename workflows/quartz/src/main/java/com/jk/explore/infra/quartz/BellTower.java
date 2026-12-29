package com.jk.explore.infra.quartz;

import static org.quartz.CronScheduleBuilder.cronSchedule;
import static org.quartz.JobBuilder.newJob;
import static org.quartz.SimpleScheduleBuilder.simpleSchedule;
import static org.quartz.TriggerBuilder.newTrigger;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.TimeZone;
import java.util.concurrent.TimeUnit;
import org.quartz.JobDetail;
import org.quartz.JobKey;
import org.quartz.Scheduler;
import org.quartz.SimpleTrigger;
import org.quartz.Trigger;
import org.quartz.TriggerUtils;
import org.quartz.impl.calendar.HolidayCalendar;
import org.quartz.spi.OperableTrigger;

/** A village bell tower. The bell has to ring at the right times, even when the bell-ringer is not there. */
public final class BellTower {

    private static final DateTimeFormatter DAY = DateTimeFormatter.ofPattern("EEE d MMM HH:mm", Locale.ENGLISH);
    private static final ZoneId ZONE = ZoneOffset.UTC;

    private BellTower() {
    }

    public static void main(String[] args) throws Exception {
        System.out.print(run());
    }

    public static String run() throws Exception {
        Story story = new Story();
        Ring.HEARD.clear();
        Scheduler tower = Towers.inTheHead("tower");
        tower.start();

        story.moment("THREE TIMES, THEN STOP");
        JobDetail small = newJob(Ring.class).withIdentity("small bell").usingJobData("bell", "ding").build();
        tower.scheduleJob(small, newTrigger().startNow()
                .withSchedule(simpleSchedule().withIntervalInMilliseconds(100).withRepeatCount(2)).build());
        story.say("the village hears: " + Ring.nextBell() + ", " + Ring.nextBell() + ", " + Ring.nextBell());

        story.moment("A RULE FOR THE WHOLE YEAR");
        String rule = "0 0 9 ? * SUN";
        Trigger sunday = newTrigger().withIdentity("sunday").startAt(date(2030, 12, 20))
                .withSchedule(cronSchedule(rule).inTimeZone(TimeZone.getTimeZone(ZONE))).build();
        story.say("\"" + rule + "\" means: every Sunday at nine");
        story.say("next times: " + times(sunday, null));

        story.moment("NOT ON HOLIDAYS");
        HolidayCalendar holidays = new HolidayCalendar(TimeZone.getTimeZone(ZONE));
        holidays.addExcludedDate(date(2030, 12, 29));
        story.say("the 29th is a day off: " + times(sunday, holidays));

        story.moment("ONE AT A TIME");
        JobDetail wind = newJob(WindTheClock.class).withIdentity("wind").build();
        tower.scheduleJob(wind, newTrigger().startNow()
                .withSchedule(simpleSchedule().withIntervalInMilliseconds(10).withRepeatCount(3)
                        .withMisfireHandlingInstructionIgnoreMisfires()).build());
        if (!WindTheClock.done.await(20, TimeUnit.SECONDS)) {
            throw new IllegalStateException("nobody wound the clock");
        }
        story.say("winding is slow, and it is asked for 4 times in a row");
        story.say("people winding at the same moment, at most: " + WindTheClock.MOST_AT_ONCE.get());

        story.moment("THE ROPE IS STUCK");
        tower.scheduleJob(newJob(RustyBell.class).build(), newTrigger().startNow().build());
        story.say("the old bell fails twice, and is tried again: " + Ring.nextBell());

        story.moment("THE BELL-RINGER OVERSLEPT");
        tower.standby();
        tower.scheduleJob(newJob(Ring.class).usingJobData("bell", "DONG").build(), newTrigger().startNow()
                .withSchedule(simpleSchedule().withMisfireHandlingInstructionFireNow()).build());
        story.say("the bell should ring now, but the ringer is asleep, bells heard: " + Ring.HEARD.size());
        tower.start();
        story.say("he wakes up and rings it late: " + Ring.nextBell());
        tower.shutdown(true);

        story.moment("WRITTEN IN A BOOK");
        Towers.prepareBook();
        Scheduler monday = Towers.withBook("church", "Otto");
        JobDetail big = newJob(Ring.class).withIdentity("big bell").usingJobData("bell", "DONG").storeDurably().build();
        monday.addJob(big, true);
        monday.scheduleJob(newTrigger().withIdentity("evening").forJob(big)
                .startAt(new Date(System.currentTimeMillis() + TimeUnit.DAYS.toMillis(1))).build());
        monday.shutdown(true);
        Scheduler otto = Towers.withBook("church", "Otto");
        story.say("the tower is closed and opened again, bells in the book: "
                + (otto.checkExists(new JobKey("big bell")) ? "big bell" : "none"));

        story.moment("TWO RINGERS, ONE BELL");
        Scheduler lena = Towers.withBook("church", "Lena");
        otto.start();
        lena.start();
        SimpleTrigger five = newTrigger().withIdentity("five").forJob(big).startNow()
                .withSchedule(simpleSchedule().withIntervalInMilliseconds(100).withRepeatCount(4)).build();
        otto.scheduleJob(five);
        List<String> bells = new ArrayList<>();
        for (int i = 0; i < 5; i++) {
            bells.add(Ring.nextBell());
        }
        Thread.sleep(500);
        story.say("Otto and Lena read the same book, 5 rings are planned, rings heard: " + (bells.size() + Ring.HEARD.size()));
        otto.shutdown(true);
        lena.scheduleJob(newTrigger().withIdentity("last").forJob(big).startNow().build());
        story.say("Otto goes home, Lena rings alone: " + Ring.nextBell());
        lena.shutdown(true);
        return story.text();
    }

    private static String times(Trigger trigger, org.quartz.Calendar calendar) {
        List<Date> dates = TriggerUtils.computeFireTimes((OperableTrigger) trigger, calendar, 3);
        return String.join(", ", dates.stream().map(date -> DAY.format(date.toInstant().atZone(ZONE))).toList());
    }

    private static Date date(int year, int month, int day) {
        return Date.from(LocalDateTime.of(year, month, day, 0, 0).atZone(ZONE).toInstant());
    }
}
