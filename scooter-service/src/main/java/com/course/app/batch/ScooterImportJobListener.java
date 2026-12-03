package com.course.app.batch;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.batch.core.JobExecution;
import org.springframework.batch.core.JobExecutionListener;
import org.springframework.batch.core.BatchStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

@Component
public class ScooterImportJobListener implements JobExecutionListener {

    private static final Logger log = LoggerFactory.getLogger(ScooterImportJobListener.class);

    private final JdbcTemplate jdbcTemplate;

    public ScooterImportJobListener(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public void afterJob(JobExecution jobExecution) {
        var parameters = jobExecution.getJobParameters();
        String filePath = parameters.getString("filePath");
        try {
            if (jobExecution.getStatus() != BatchStatus.COMPLETED) {
                return;
            }
            jdbcTemplate.update("""
                    INSERT INTO imported_files (sha256, file_name, job_execution_id)
                    VALUES (?, ?, ?)
                    ON CONFLICT (sha256) DO NOTHING
                    """,
                    parameters.getString("sha256"),
                    parameters.getString("fileName"),
                    jobExecution.getId());
        } finally {
            if (filePath != null) {
                try {
                    Files.deleteIfExists(Path.of(filePath));
                } catch (IOException exception) {
                    log.error("Could not remove temporary scooter import file {}", filePath, exception);
                }
            }
        }
    }
}
