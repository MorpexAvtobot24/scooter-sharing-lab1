package com.course.app.batch;

import com.course.app.scooter.Scooter;
import com.course.app.scooter.ScooterRepository;
import org.springframework.batch.core.Job;
import org.springframework.batch.core.Step;
import org.springframework.batch.core.job.builder.JobBuilder;
import org.springframework.batch.core.launch.support.TaskExecutorJobLauncher;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.step.builder.StepBuilder;
import org.springframework.batch.item.file.FlatFileItemReader;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.task.SimpleAsyncTaskExecutor;
import org.springframework.transaction.PlatformTransactionManager;

@Configuration
public class ScooterImportJobConfiguration {

    @Bean
    public org.springframework.batch.core.launch.JobLauncher jobLauncher(JobRepository jobRepository)
            throws Exception {
        TaskExecutorJobLauncher launcher = new TaskExecutorJobLauncher();
        launcher.setJobRepository(jobRepository);
        launcher.setTaskExecutor(new SimpleAsyncTaskExecutor("scooter-import-"));
        launcher.afterPropertiesSet();
        return launcher;
    }

    @Bean
    public Job scooterCsvImportJob(
            JobRepository jobRepository,
            @Qualifier("scooterCsvImportStep") Step scooterCsvImportStep,
            ScooterImportJobListener jobListener) {
        return new JobBuilder("scooterCsvImportJob", jobRepository)
                .listener(jobListener)
                .start(scooterCsvImportStep)
                .build();
    }

    @Bean
    public Step scooterCsvImportStep(
            JobRepository jobRepository,
            PlatformTransactionManager transactionManager,
            FlatFileItemReader<ScooterCsvRow> scooterCsvReader,
            ScooterCsvProcessor processor,
            ScooterRepository repository,
            ScooterImportSkipListener skipListener,
            BatchImportSecurityListener securityListener,
            @Value("${app.batch.scooter-import.chunk-size:5}") int chunkSize,
            @Value("${app.batch.scooter-import.skip-limit:10}") int skipLimit) {
        return new StepBuilder("scooterCsvImportStep", jobRepository)
                .<ScooterCsvRow, Scooter>chunk(chunkSize, transactionManager)
                .reader(scooterCsvReader)
                .processor(processor)
                .writer(items -> repository.saveAll(items.getItems()))
                .faultTolerant()
                .skip(InvalidCsvRowException.class)
                .skip(org.springframework.batch.item.file.FlatFileParseException.class)
                .skipLimit(skipLimit)
                .listener((org.springframework.batch.core.SkipListener<ScooterCsvRow, Scooter>) skipListener)
                .listener((org.springframework.batch.core.StepExecutionListener) skipListener)
                .listener(securityListener)
                .build();
    }
}
