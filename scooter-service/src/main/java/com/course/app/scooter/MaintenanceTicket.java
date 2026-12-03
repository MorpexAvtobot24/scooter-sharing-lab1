package com.course.app.scooter;

import com.course.app.audit.AuditableEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import org.hibernate.envers.Audited;

@Entity
@Audited
@Table(name = "maintenance_tickets")
public class MaintenanceTicket extends AuditableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "scooter_id", nullable = false)
    private Long scooterId;

    @Column(nullable = false, length = 500)
    private String description;

    @Column(nullable = false, length = 32)
    private String status;

    protected MaintenanceTicket() {
    }

    public Long getId() {
        return id;
    }

    public Long getScooterId() {
        return scooterId;
    }

    public String getDescription() {
        return description;
    }

    public String getStatus() {
        return status;
    }
}
