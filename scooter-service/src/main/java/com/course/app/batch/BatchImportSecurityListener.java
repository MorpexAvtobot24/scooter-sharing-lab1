package com.course.app.batch;

import org.springframework.batch.core.ExitStatus;
import org.springframework.batch.core.StepExecution;
import org.springframework.batch.core.StepExecutionListener;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.AuthorityUtils;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

@Component
public class BatchImportSecurityListener implements StepExecutionListener {

    @Override
    public void beforeStep(StepExecution stepExecution) {
        var authentication = UsernamePasswordAuthenticationToken.authenticated(
                "BATCH_IMPORT", "N/A", AuthorityUtils.NO_AUTHORITIES);
        var context = SecurityContextHolder.createEmptyContext();
        context.setAuthentication(authentication);
        SecurityContextHolder.setContext(context);
    }

    @Override
    public ExitStatus afterStep(StepExecution stepExecution) {
        SecurityContextHolder.clearContext();
        return null;
    }
}
