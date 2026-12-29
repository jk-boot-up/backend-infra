package com.jk.explore.infra.springbatch;

import java.nio.file.Path;
import javax.sql.DataSource;
import org.springframework.batch.core.configuration.annotation.EnableBatchProcessing;
import org.springframework.batch.core.configuration.annotation.EnableJdbcJobRepository;
import org.springframework.batch.core.job.Job;
import org.springframework.batch.core.job.builder.JobBuilder;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.step.Step;
import org.springframework.batch.core.step.builder.StepBuilder;
import org.springframework.batch.infrastructure.item.file.FlatFileItemReader;
import org.springframework.batch.infrastructure.item.file.FlatFileParseException;
import org.springframework.batch.infrastructure.item.file.builder.FlatFileItemReaderBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.FileSystemResource;
import org.springframework.dao.TransientDataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.embedded.EmbeddedDatabaseBuilder;
import org.springframework.jdbc.datasource.embedded.EmbeddedDatabaseType;
import org.springframework.jdbc.support.JdbcTransactionManager;
import org.springframework.transaction.PlatformTransactionManager;

/** The job: read a line, work out the bill, write a pile of bills. Spring Batch keeps its log book in the database. */
@Configuration
@EnableBatchProcessing
@EnableJdbcJobRepository
class Waterworks {

    static final int PILE = 100;
    private static final int UNREADABLE_ALLOWED = 5;

    private final JobRepository logBook;
    private final PlatformTransactionManager transactions;

    Waterworks(JobRepository logBook, PlatformTransactionManager transactions) {
        this.logBook = logBook;
        this.transactions = transactions;
    }

    /** One job for one file. The reader remembers its place in the file after every pile. */
    Job bills(Path file, Office office) {
        FlatFileItemReader<Reading> reader = new FlatFileItemReaderBuilder<Reading>()
                .name("readings").resource(new FileSystemResource(file)).lineMapper((line, number) -> Reading.parse(line)).build();
        Step write = new StepBuilder("write bills", logBook).<Reading, Bill>chunk(PILE)
                .transactionManager(transactions)
                .reader(reader).processor(Bill::of).writer(office)
                .faultTolerant()
                .skip(FlatFileParseException.class, Reading.Unreadable.class)
                .skipLimit(UNREADABLE_ALLOWED)
                .retry(TransientDataAccessException.class).retryLimit(3)
                .build();
        return new JobBuilder("water bills", logBook).start(write).build();
    }

    @Configuration
    static class Database {

        @Bean
        DataSource dataSource() {
            return new EmbeddedDatabaseBuilder().setType(EmbeddedDatabaseType.H2).generateUniqueName(true)
                    .addScript("/org/springframework/batch/core/schema-h2.sql").addScript("/bills.sql").build();
        }

        @Bean
        JdbcTransactionManager transactionManager(DataSource dataSource) {
            return new JdbcTransactionManager(dataSource);
        }

        @Bean
        Office office(DataSource dataSource) {
            return new Office(new JdbcTemplate(dataSource));
        }
    }
}
