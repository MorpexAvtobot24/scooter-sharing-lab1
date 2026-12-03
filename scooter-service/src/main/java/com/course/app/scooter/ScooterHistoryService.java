package com.course.app.scooter;

import com.course.app.audit.CustomRevisionEntity;
import jakarta.persistence.EntityManager;
import org.hibernate.envers.AuditReader;
import org.hibernate.envers.AuditReaderFactory;
import org.hibernate.envers.RevisionType;
import org.hibernate.envers.query.AuditEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;

@Service
public class ScooterHistoryService {

    private final EntityManager entityManager;

    public ScooterHistoryService(EntityManager entityManager) {
        this.entityManager = entityManager;
    }

    @Transactional(readOnly = true)
    public List<ScooterHistoryEntry> findHistory(Long scooterId) {
        AuditReader reader = AuditReaderFactory.get(entityManager);
        @SuppressWarnings("unchecked")
        List<Object[]> rows = reader.createQuery()
                .forRevisionsOfEntity(Scooter.class, false, true)
                .add(AuditEntity.id().eq(scooterId))
                .getResultList();

        return rows.stream().map(row -> {
            Scooter scooter = (Scooter) row[0];
            CustomRevisionEntity revision = (CustomRevisionEntity) row[1];
            RevisionType type = (RevisionType) row[2];
            ScooterHistoryEntry.ScooterState state = new ScooterHistoryEntry.ScooterState(
                    scooter.getId(),
                    scooter.getSerialNumber(),
                    scooter.getModel(),
                    scooter.getBatteryLevel(),
                    scooter.getPricePerMinute(),
                    scooter.getStatus(),
                    scooter.getCreatedAt(),
                    scooter.getCreatedBy(),
                    scooter.getUpdatedAt(),
                    scooter.getUpdatedBy());
            return new ScooterHistoryEntry(
                    revision.getRevision(),
                    type.name(),
                    Instant.ofEpochMilli(revision.getTimestamp()),
                    revision.getModifiedBy(),
                    state);
        }).toList();
    }
}
