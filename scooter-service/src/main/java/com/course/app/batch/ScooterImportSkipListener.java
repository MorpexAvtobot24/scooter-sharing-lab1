package com.course.app.batch;

import com.course.app.scooter.Scooter;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.batch.core.StepExecution;
import org.springframework.batch.core.StepExecutionListener;
import org.springframework.batch.core.listener.SkipListenerSupport;
import org.springframework.batch.item.file.FlatFileParseException;
import org.springframework.stereotype.Component;

@Component
public class ScooterImportSkipListener extends SkipListenerSupport<ScooterCsvRow, Scooter>
        implements StepExecutionListener {

    private static final Logger log = LoggerFactory.getLogger(ScooterImportSkipListener.class);
    private StepExecution stepExecution;

    @Override
    public void beforeStep(StepExecution stepExecution) {
        this.stepExecution = stepExecution;
    }

    @Override
    public void onSkipInRead(Throwable throwable) {
        int lineNumber = throwable instanceof FlatFileParseException parseException
                ? parseException.getLineNumber()
                : Math.toIntExact(stepExecution.getReadCount() + 2);
        log.warn("Skipping invalid scooter CSV row at line {}: {}", lineNumber, throwable.getMessage());
    }

    @Override
    public void onSkipInProcess(ScooterCsvRow item, Throwable throwable) {
        log.warn("Skipping invalid scooter CSV row at line {}: {}", item.lineNumber(), throwable.getMessage());
    }

    @Override
    public void onSkipInWrite(Scooter item, Throwable throwable) {
        log.warn("Skipping scooter row during write: {}", throwable.getMessage());
    }
}
