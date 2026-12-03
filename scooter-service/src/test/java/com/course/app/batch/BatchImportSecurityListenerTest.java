package com.course.app.batch;

import com.course.app.audit.SecurityAuditorAware;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.batch.core.JobExecution;
import org.springframework.batch.core.StepExecution;
import org.springframework.security.core.context.SecurityContextHolder;

import static org.junit.jupiter.api.Assertions.assertEquals;

class BatchImportSecurityListenerTest {

    @AfterEach
    void clearContext() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void stepUsesBatchImportIdentityAndClearsItAfterwards() {
        BatchImportSecurityListener listener = new BatchImportSecurityListener();
        StepExecution stepExecution = new StepExecution("import", new JobExecution(1L));

        listener.beforeStep(stepExecution);
        assertEquals("BATCH_IMPORT", SecurityAuditorAware.currentAuditor());

        listener.afterStep(stepExecution);
        assertEquals("SYSTEM", SecurityAuditorAware.currentAuditor());
    }
}
