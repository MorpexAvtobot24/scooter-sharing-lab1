package com.course.app.batch;

import com.course.app.scooter.Scooter;
import com.course.app.scooter.ScooterRepository;
import com.course.app.scooter.ScooterStatus;
import org.springframework.batch.item.ItemProcessor;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component
public class ScooterCsvProcessor implements ItemProcessor<ScooterCsvRow, Scooter> {

    private final ScooterRepository scooterRepository;

    public ScooterCsvProcessor(ScooterRepository scooterRepository) {
        this.scooterRepository = scooterRepository;
    }

    @Override
    public Scooter process(ScooterCsvRow row) {
        String serialNumber = row.serialNumber() == null ? "" : row.serialNumber().trim();
        String model = row.model() == null ? "" : row.model().trim();
        if (serialNumber.isBlank() || serialNumber.length() > 64) {
            throw invalid(row, "serial number must contain 1 to 64 characters");
        }
        if (model.isBlank() || model.length() > 120) {
            throw invalid(row, "model must contain 1 to 120 characters");
        }

        int batteryLevel;
        BigDecimal pricePerMinute;
        ScooterStatus status;
        try {
            batteryLevel = Integer.parseInt(row.batteryLevel().trim());
            pricePerMinute = row.pricePerMinute() == null || row.pricePerMinute().isBlank()
                    ? new BigDecimal("0.25")
                    : new BigDecimal(row.pricePerMinute().trim());
            status = row.status() == null || row.status().isBlank()
                    ? ScooterStatus.AVAILABLE
                    : ScooterStatus.valueOf(row.status().trim().toUpperCase());
        } catch (RuntimeException exception) {
            throw invalid(row, "battery, price, or status has an invalid value", exception);
        }
        if (batteryLevel < 0 || batteryLevel > 100) {
            throw invalid(row, "battery level must be between 0 and 100");
        }
        if (pricePerMinute.signum() <= 0 || pricePerMinute.scale() > 2
                || pricePerMinute.precision() - pricePerMinute.scale() > 6) {
            throw invalid(row, "price per minute must be positive and fit DECIMAL(8,2)");
        }

        Scooter scooter = scooterRepository.findBySerialNumber(serialNumber).orElseGet(Scooter::new);
        boolean isNew = scooter.getId() == null;
        boolean changed = isNew
                || !model.equals(scooter.getModel())
                || !Integer.valueOf(batteryLevel).equals(scooter.getBatteryLevel())
                || pricePerMinute.compareTo(scooter.getPricePerMinute()) != 0
                || status != scooter.getStatus();
        if (!changed) {
            return null;
        }

        scooter.setSerialNumber(serialNumber);
        scooter.setModel(model);
        scooter.setBatteryLevel(batteryLevel);
        scooter.setPricePerMinute(pricePerMinute);
        scooter.setStatus(status);
        return scooter;
    }

    private InvalidCsvRowException invalid(ScooterCsvRow row, String message) {
        return new InvalidCsvRowException("Line " + row.lineNumber() + ": " + message);
    }

    private InvalidCsvRowException invalid(ScooterCsvRow row, String message, Throwable cause) {
        return new InvalidCsvRowException("Line " + row.lineNumber() + ": " + message, cause);
    }
}
