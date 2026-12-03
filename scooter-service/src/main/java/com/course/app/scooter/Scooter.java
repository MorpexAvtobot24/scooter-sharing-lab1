package com.course.app.scooter;

import com.course.app.audit.AuditableEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import org.hibernate.envers.Audited;
import org.hibernate.envers.NotAudited;

import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Audited
@Table(name = "scooters", uniqueConstraints = {
        @UniqueConstraint(name = "uk_scooters_serial_number", columnNames = "serial_number")
})
public class Scooter extends AuditableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "serial_number", nullable = false, length = 64)
    private String serialNumber;

    @Column(nullable = false, length = 120)
    private String model;

    @Column(name = "battery_level", nullable = false)
    private Integer batteryLevel;

    @Column(name = "price_per_minute", nullable = false, precision = 8, scale = 2)
    private BigDecimal pricePerMinute;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 32)
    private ScooterStatus status;

    /**
     * High-frequency telemetry is operational data, not a business state change.
     */
    @NotAudited
    @Column(name = "last_ping_at")
    private Instant lastPingAt;

    public Scooter() {
    }

    public Long getId() {
        return id;
    }

    public String getSerialNumber() {
        return serialNumber;
    }

    public void setSerialNumber(String serialNumber) {
        this.serialNumber = serialNumber;
    }

    public String getModel() {
        return model;
    }

    public void setModel(String model) {
        this.model = model;
    }

    public Integer getBatteryLevel() {
        return batteryLevel;
    }

    public void setBatteryLevel(Integer batteryLevel) {
        this.batteryLevel = batteryLevel;
    }

    public BigDecimal getPricePerMinute() {
        return pricePerMinute;
    }

    public void setPricePerMinute(BigDecimal pricePerMinute) {
        this.pricePerMinute = pricePerMinute;
    }

    public ScooterStatus getStatus() {
        return status;
    }

    public void setStatus(ScooterStatus status) {
        this.status = status;
    }
}
