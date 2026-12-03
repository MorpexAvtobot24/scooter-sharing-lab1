package com.course.app.batch;

import org.springframework.batch.core.Job;
import org.springframework.batch.core.JobExecution;
import org.springframework.batch.core.JobParameters;
import org.springframework.batch.core.JobParametersBuilder;
import org.springframework.batch.core.explore.JobExplorer;
import org.springframework.batch.core.launch.JobLauncher;
import org.springframework.batch.core.repository.JobExecutionAlreadyRunningException;
import org.springframework.batch.core.repository.JobInstanceAlreadyCompleteException;
import org.springframework.batch.core.repository.JobRestartException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.security.DigestInputStream;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;

@Service
public class ScooterImportService {

    private final JobLauncher jobLauncher;
    private final Job scooterCsvImportJob;
    private final JobExplorer jobExplorer;
    private final JdbcTemplate jdbcTemplate;

    public ScooterImportService(
            JobLauncher jobLauncher,
            Job scooterCsvImportJob,
            JobExplorer jobExplorer,
            JdbcTemplate jdbcTemplate) {
        this.jobLauncher = jobLauncher;
        this.scooterCsvImportJob = scooterCsvImportJob;
        this.jobExplorer = jobExplorer;
        this.jdbcTemplate = jdbcTemplate;
    }

    public ScooterImportSubmission submit(MultipartFile upload, boolean force) {
        String fileName = safeFileName(upload.getOriginalFilename());
        if (upload.isEmpty()) {
            throw new IllegalArgumentException("CSV file must not be empty");
        }

        Path temporaryFile;
        try {
            temporaryFile = Files.createTempFile("scooter-import-", ".csv");
            try (InputStream input = upload.getInputStream()) {
                Files.copy(input, temporaryFile, StandardCopyOption.REPLACE_EXISTING);
            }
        } catch (IOException exception) {
            throw new IllegalStateException("Could not store uploaded CSV file", exception);
        }

        try {
            String sha256 = sha256(temporaryFile);
            if (!force && wasImported(sha256)) {
                throw new DuplicateImportException(fileName);
            }

            JobParameters parameters = new JobParametersBuilder()
                    .addString("filePath", temporaryFile.toAbsolutePath().toString(), false)
                    .addString("fileName", fileName, false)
                    .addString("sha256", sha256, false)
                    .addLong("requestId", System.nanoTime(), true)
                    .toJobParameters();
            JobExecution execution = jobLauncher.run(scooterCsvImportJob, parameters);
            return new ScooterImportSubmission(execution.getId());
        } catch (JobExecutionAlreadyRunningException
                 | JobRestartException
                 | JobInstanceAlreadyCompleteException
                 | org.springframework.batch.core.JobParametersInvalidException exception) {
            deleteTemporaryFile(temporaryFile);
            throw new IllegalStateException("Could not start scooter CSV import", exception);
        } catch (RuntimeException exception) {
            deleteTemporaryFile(temporaryFile);
            throw exception;
        }
    }

    public ScooterImportStatus findStatus(long executionId) {
        JobExecution execution = jobExplorer.getJobExecution(executionId);
        if (execution == null) {
            return null;
        }
        long readCount = 0;
        long writeCount = 0;
        long filterCount = 0;
        long skipCount = 0;
        for (var step : execution.getStepExecutions()) {
            readCount += step.getReadCount();
            writeCount += step.getWriteCount();
            filterCount += step.getFilterCount();
            skipCount += step.getSkipCount();
        }
        return new ScooterImportStatus(
                executionId,
                execution.getStatus().name(),
                readCount,
                writeCount,
                filterCount,
                skipCount);
    }

    private boolean wasImported(String sha256) {
        return Boolean.TRUE.equals(jdbcTemplate.queryForObject(
                "SELECT EXISTS (SELECT 1 FROM imported_files WHERE sha256 = ?)",
                Boolean.class,
                sha256));
    }

    private String safeFileName(String fileName) {
        if (fileName == null || fileName.isBlank()
                || fileName.length() > 255
                || fileName.contains("..")
                || fileName.contains("/")
                || fileName.contains("\\")) {
            throw new IllegalArgumentException("Unsafe file name");
        }
        Path path = Path.of(fileName);
        String normalized = path.getFileName().toString();
        if (!normalized.equals(fileName)) {
            throw new IllegalArgumentException("Unsafe file name");
        }
        return normalized;
    }

    private String sha256(Path path) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            try (InputStream input = Files.newInputStream(path);
                 DigestInputStream digestInput = new DigestInputStream(input, digest)) {
                digestInput.transferTo(java.io.OutputStream.nullOutputStream());
            }
            return HexFormat.of().formatHex(digest.digest());
        } catch (IOException | NoSuchAlgorithmException exception) {
            throw new IllegalStateException("Could not calculate uploaded file hash", exception);
        }
    }

    private void deleteTemporaryFile(Path file) {
        try {
            Files.deleteIfExists(file);
        } catch (IOException exception) {
            throw new IllegalStateException("Could not remove temporary scooter import file", exception);
        }
    }
}
