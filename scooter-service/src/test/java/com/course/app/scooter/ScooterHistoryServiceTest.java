package com.course.app.scooter;

import com.course.app.audit.CustomRevisionEntity;
import jakarta.persistence.EntityManager;
import org.hibernate.envers.AuditReader;
import org.hibernate.envers.AuditReaderFactory;
import org.hibernate.envers.RevisionType;
import org.hibernate.envers.query.AuditQuery;
import org.hibernate.envers.query.AuditQueryCreator;
import org.hibernate.envers.query.criteria.AuditCriterion;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;
import org.springframework.test.util.ReflectionTestUtils;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.when;

class ScooterHistoryServiceTest {

    @Test
    void mapsEnversRevisionsToHistoryAndLeavesNotAuditedTelemetryOut() throws NoSuchFieldException {
        EntityManager entityManager = mock(EntityManager.class);
        AuditReader reader = mock(AuditReader.class);
        AuditQueryCreator queryCreator = mock(AuditQueryCreator.class);
        AuditQuery query = mock(AuditQuery.class);
        Scooter scooter = new Scooter();
        ReflectionTestUtils.setField(scooter, "id", 5L);
        scooter.setSerialNumber("SC-5");
        scooter.setModel("Model 5");
        scooter.setBatteryLevel(83);
        scooter.setPricePerMinute(new BigDecimal("0.25"));
        scooter.setStatus(ScooterStatus.AVAILABLE);
        CustomRevisionEntity revision = new CustomRevisionEntity();
        ReflectionTestUtils.setField(revision, "revision", 12);
        ReflectionTestUtils.setField(revision, "timestamp", 1_700_000_000_000L);
        revision.setModifiedBy("alice");
        Object[] auditRow = {scooter, revision, RevisionType.MOD};

        when(reader.createQuery()).thenReturn(queryCreator);
        when(queryCreator.forRevisionsOfEntity(Scooter.class, false, true)).thenReturn(query);
        when(query.add(any(AuditCriterion.class))).thenReturn(query);
        when(query.getResultList()).thenReturn(Collections.singletonList(auditRow));

        try (MockedStatic<AuditReaderFactory> auditReaderFactory = mockStatic(AuditReaderFactory.class)) {
            auditReaderFactory.when(() -> AuditReaderFactory.get(entityManager)).thenReturn(reader);

            List<ScooterHistoryEntry> history = new ScooterHistoryService(entityManager).findHistory(5L);

            assertEquals(1, history.size());
            assertEquals(12, history.get(0).revision());
            assertEquals("MOD", history.get(0).changeType());
            assertEquals("alice", history.get(0).author());
            assertEquals(Instant.ofEpochMilli(1_700_000_000_000L), history.get(0).changedAt());
            assertEquals("Model 5", history.get(0).state().model());
            assertThrows(NoSuchFieldException.class,
                    () -> ScooterHistoryEntry.ScooterState.class.getDeclaredField("lastPingAt"));
            assertNotNull(Scooter.class.getDeclaredField("lastPingAt")
                    .getAnnotation(org.hibernate.envers.NotAudited.class));
        }
    }
}
