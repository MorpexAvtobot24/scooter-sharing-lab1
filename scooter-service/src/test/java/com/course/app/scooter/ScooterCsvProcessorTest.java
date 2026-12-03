package com.course.app.scooter;

import com.course.app.batch.InvalidCsvRowException;
import com.course.app.batch.ScooterCsvProcessor;
import com.course.app.batch.ScooterCsvRow;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ScooterCsvProcessorTest {

    @Mock
    private ScooterRepository repository;

    @Test
    void createsScooterAndUsesDefaultsForOptionalCsvColumns() throws Exception {
        when(repository.findBySerialNumber("SC-CSV-1")).thenReturn(Optional.empty());

        Scooter scooter = new ScooterCsvProcessor(repository).process(
                new ScooterCsvRow(2, "SC-CSV-1", "Model A", "75", "", ""));

        assertEquals("SC-CSV-1", scooter.getSerialNumber());
        assertEquals(new BigDecimal("0.25"), scooter.getPricePerMinute());
        assertEquals(ScooterStatus.AVAILABLE, scooter.getStatus());
    }

    @Test
    void filtersExistingScooterWhenBusinessFieldsAreUnchanged() throws Exception {
        Scooter existing = new Scooter();
        ReflectionTestUtils.setField(existing, "id", 1L);
        existing.setSerialNumber("SC-CSV-1");
        existing.setModel("Model A");
        existing.setBatteryLevel(75);
        existing.setPricePerMinute(new BigDecimal("0.25"));
        existing.setStatus(ScooterStatus.AVAILABLE);
        when(repository.findBySerialNumber("SC-CSV-1")).thenReturn(Optional.of(existing));

        assertNull(new ScooterCsvProcessor(repository).process(
                new ScooterCsvRow(2, "SC-CSV-1", "Model A", "75", "0.25", "AVAILABLE")));
    }

    @Test
    void rejectsBatteryLevelOutsideSupportedRange() {
        assertThrows(InvalidCsvRowException.class, () -> new ScooterCsvProcessor(repository).process(
                new ScooterCsvRow(4, "SC-CSV-1", "Model A", "101", "0.25", "AVAILABLE")));
    }

    @Test
    void updatesExistingScooterWhenBusinessFieldsChange() throws Exception {
        Scooter existing = new Scooter();
        ReflectionTestUtils.setField(existing, "id", 1L);
        existing.setSerialNumber("SC-CSV-1");
        existing.setModel("Model A");
        existing.setBatteryLevel(75);
        existing.setPricePerMinute(new BigDecimal("0.25"));
        existing.setStatus(ScooterStatus.AVAILABLE);
        when(repository.findBySerialNumber("SC-CSV-1")).thenReturn(Optional.of(existing));

        Scooter updated = new ScooterCsvProcessor(repository).process(
                new ScooterCsvRow(2, "SC-CSV-1", "Model B", "80", "0.30", "IN_USE"));

        assertEquals("Model B", updated.getModel());
        assertEquals(80, updated.getBatteryLevel());
        assertEquals(new BigDecimal("0.30"), updated.getPricePerMinute());
        assertEquals(ScooterStatus.IN_USE, updated.getStatus());
    }
}
