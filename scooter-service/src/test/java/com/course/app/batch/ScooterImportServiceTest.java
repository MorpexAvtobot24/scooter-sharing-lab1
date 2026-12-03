package com.course.app.batch;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.ArgumentCaptor;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.batch.core.Job;
import org.springframework.batch.core.JobExecution;
import org.springframework.batch.core.JobParameters;
import org.springframework.batch.core.StepExecution;
import org.springframework.batch.core.explore.JobExplorer;
import org.springframework.batch.core.launch.JobLauncher;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.mock.web.MockMultipartFile;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ScooterImportServiceTest {

    @Mock
    private JobLauncher jobLauncher;

    @Mock
    private Job job;

    @Mock
    private JobExplorer jobExplorer;

    @Mock
    private JdbcTemplate jdbcTemplate;

    private Path launchedFile;

    @AfterEach
    void removeTemporaryFile() throws Exception {
        if (launchedFile != null) {
            Files.deleteIfExists(launchedFile);
        }
    }

    @Test
    void duplicateSuccessfulFileIsRejectedUnlessForceIsSet() throws Exception {
        ScooterImportService service = new ScooterImportService(jobLauncher, job, jobExplorer, jdbcTemplate);
        MockMultipartFile file = csv("scooters.csv", "serial_number,model,battery_level\nSC-1,Model,90\n");
        when(jdbcTemplate.queryForObject(anyString(), eq(Boolean.class), any(Object[].class))).thenReturn(true);

        assertThrows(DuplicateImportException.class, () -> service.submit(file, false));

        JobExecution execution = new JobExecution(42L);
        doReturn(execution).when(jobLauncher).run(eq(job), any(JobParameters.class));
        ScooterImportSubmission result = service.submit(file, true);

        assertEquals(42L, result.executionId());
        ArgumentCaptor<JobParameters> parameters = ArgumentCaptor.forClass(JobParameters.class);
        verify(jobLauncher).run(eq(job), parameters.capture());
        launchedFile = Path.of(parameters.getValue().getString("filePath"));
    }

    @Test
    void pathTraversalFileNameIsRejected() {
        ScooterImportService service = new ScooterImportService(jobLauncher, job, jobExplorer, jdbcTemplate);

        assertThrows(IllegalArgumentException.class, () -> service.submit(
                csv("../outside.csv", "header\n"), false));
    }

    @Test
    void statusAggregatesReadWriteFilterAndSkipCounts() {
        JobExecution execution = new JobExecution(81L);
        StepExecution step = new StepExecution("scooterCsvImportStep", execution);
        step.setReadCount(8);
        step.setWriteCount(3);
        step.setFilterCount(4);
        step.setReadSkipCount(1);
        step.setProcessSkipCount(2);
        step.setWriteSkipCount(1);
        execution.addStepExecutions(java.util.List.of(step));
        when(jobExplorer.getJobExecution(81L)).thenReturn(execution);
        ScooterImportService service = new ScooterImportService(jobLauncher, job, jobExplorer, jdbcTemplate);

        ScooterImportStatus result = service.findStatus(81L);

        assertEquals(8, result.readCount());
        assertEquals(3, result.writeCount());
        assertEquals(4, result.filterCount());
        assertEquals(4, result.skipCount());
    }

    private static MockMultipartFile csv(String name, String content) {
        return new MockMultipartFile("file", name, "text/csv", content.getBytes());
    }
}
