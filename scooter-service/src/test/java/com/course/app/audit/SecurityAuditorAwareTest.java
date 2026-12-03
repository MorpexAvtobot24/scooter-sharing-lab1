package com.course.app.audit;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.AuthorityUtils;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.data.annotation.CreatedBy;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedBy;
import org.springframework.data.annotation.LastModifiedDate;

import static org.junit.jupiter.api.Assertions.assertEquals;

class SecurityAuditorAwareTest {

    private final SecurityAuditorAware auditorAware = new SecurityAuditorAware();

    @AfterEach
    void clearSecurityContext() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void authenticatedPrincipalIsReturnedAsAuditor() {
        SecurityContextHolder.getContext().setAuthentication(
                UsernamePasswordAuthenticationToken.authenticated(
                        "alice", "secret", AuthorityUtils.NO_AUTHORITIES));

        assertEquals("alice", auditorAware.getCurrentAuditor().orElseThrow());
    }

    @Test
    void missingOrAnonymousPrincipalFallsBackToSystem() {
        assertEquals("SYSTEM", auditorAware.getCurrentAuditor().orElseThrow());
        SecurityContextHolder.getContext().setAuthentication(new AnonymousAuthenticationToken(
                "key", "anonymousUser", AuthorityUtils.createAuthorityList("ROLE_ANONYMOUS")));

        assertEquals("SYSTEM", auditorAware.getCurrentAuditor().orElseThrow());
    }

    @Test
    void auditableSuperclassDeclaresAllCreatedAndUpdatedAuditingFields() throws Exception {
        assertNotNullFieldAnnotation("createdAt", CreatedDate.class);
        assertNotNullFieldAnnotation("createdBy", CreatedBy.class);
        assertNotNullFieldAnnotation("updatedAt", LastModifiedDate.class);
        assertNotNullFieldAnnotation("updatedBy", LastModifiedBy.class);
    }

    private static void assertNotNullFieldAnnotation(
            String fieldName, Class<? extends java.lang.annotation.Annotation> annotation) throws Exception {
        org.junit.jupiter.api.Assertions.assertNotNull(
                AuditableEntity.class.getDeclaredField(fieldName).getAnnotation(annotation));
    }
}
