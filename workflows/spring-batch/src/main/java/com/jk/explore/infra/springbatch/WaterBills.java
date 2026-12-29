package com.jk.explore.infra.springbatch;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import org.springframework.batch.core.job.Job;
import org.springframework.batch.core.job.JobExecution;
import org.springframework.batch.core.job.parameters.JobParameters;
import org.springframework.batch.core.job.parameters.JobParametersBuilder;
import org.springframework.batch.core.launch.JobInstanceAlreadyCompleteException;
import org.springframework.batch.core.launch.JobOperator;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.step.StepExecution;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;

/** Once a month, a village waterworks turns a thousand meter readings into a thousand bills, in one night. */
public final class WaterBills {

    private WaterBills() {
    }

    public static void main(String[] args) throws Exception {
        System.out.print(run());
    }

    public static String run() throws Exception {
        Story story = new Story();
        Path file = Files.createTempFile("readings", ".csv");
        try (var spring = new AnnotationConfigApplicationContext(Waterworks.Database.class, Waterworks.class)) {
            Waterworks waterworks = spring.getBean(Waterworks.class);
            Office office = spring.getBean(Office.class);
            JobOperator night = spring.getBean(JobOperator.class);
            Job bills = waterworks.bills(file, office);

            story.moment("PILE BY PILE");
            write(file, 1000, 0);
            JobExecution january = night.start(bills, month("January"));
            story.say("1000 readings, bills written: " + office.bills() + ", in " + office.piles() + " piles");
            story.say("January: " + january.getStatus());

            story.moment("NEVER TWICE");
            try {
                night.start(bills, month("January"));
            } catch (JobInstanceAlreadyCompleteException e) {
                story.say("somebody starts January again: refused, it is already complete");
            }
            story.say("bills: " + office.bills());

            story.moment("THE POWER FAILS");
            office.emptyTheCabinet();
            office.powerFailsAtHouse(650);
            JobExecution dark = night.start(bills, month("February"));
            story.say("in the middle of a pile, at house 650: " + dark.getStatus());
            story.say("bills that are safe: " + office.bills() + ", in " + office.piles() + " full piles");

            story.moment("CARRY ON AFTER BREAKFAST");
            JobExecution morning = night.start(bills, month("February"));
            story.say("start February again: " + morning.getStatus());
            story.say("readings read this time: " + step(morning).getReadCount() + ", bills now: " + office.bills());
            office.piles();

            story.moment("LINES NOBODY CAN READ");
            office.emptyTheCabinet();
            write(file, 1000, 3);
            JobExecution march = night.start(bills, month("March"));
            story.say("3 lines are smudged: " + march.getStatus() + ", bills: " + office.bills() + ", put aside: "
                    + step(march).getSkipCount());
            office.emptyTheCabinet();
            write(file, 1000, 40);
            JobExecution april = night.start(bills, month("April"));
            story.say("40 lines are smudged: " + april.getStatus() + ", more than 5 means something is really wrong");

            story.moment("AN EMPTY PEN");
            office.emptyTheCabinet();
            office.penFails(2);
            write(file, 1000, 0);
            JobExecution may = night.start(bills, month("May"));
            story.say("writing fails twice, and works when tried again: " + may.getStatus() + ", bills: " + office.bills());

            story.moment("THE LOG BOOK");
            for (String name : new String[] {"January", "February", "March", "April", "May"}) {
                story.say(name + ": " + tries(spring, name) + ", " + last(spring, name));
            }
        } finally {
            Files.delete(file);
        }
        return story.text();
    }

    private static JobParameters month(String name) {
        return new JobParametersBuilder().addString("month", name).toJobParameters();
    }

    private static StepExecution step(JobExecution job) {
        return job.getStepExecutions().iterator().next();
    }

    private static String tries(AnnotationConfigApplicationContext spring, String month) {
        int count = executions(spring, month).size();
        return count == 1 ? "started once" : "started " + count + " times";
    }

    private static String last(AnnotationConfigApplicationContext spring, String month) {
        return "at the end " + executions(spring, month).getFirst().getStatus();
    }

    private static List<JobExecution> executions(AnnotationConfigApplicationContext spring, String month) {
        JobRepository logBook = spring.getBean(JobRepository.class);
        return logBook.getJobExecutions(logBook.getJobInstance("water bills", month(month)));
    }

    /** Writes the file of the month. Smudged lines are spread over the whole file. */
    static void write(Path file, int houses, int smudged) throws IOException {
        int every = smudged == 0 ? Integer.MAX_VALUE : houses / smudged;
        Files.writeString(file, IntStream.rangeClosed(1, houses)
                .mapToObj(house -> house % every == 0 && house / every <= smudged ? house + ";~~~" : house + ";" + (3000 + house % 7 * 500))
                .collect(Collectors.joining("\n", "", "\n")));
    }
}
