package com.course.app.batch;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.batch.item.ExecutionContext;
import org.springframework.batch.item.file.FlatFileItemReader;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ScooterCsvReaderConfigurationTest {

    @TempDir
    Path temporaryDirectory;

    @Test
    void readerSkipsHeaderAndKeepsPhysicalLineNumber() throws Exception {
        Path csv = temporaryDirectory.resolve("scooters.csv");
        Files.writeString(csv, """
                serial_number,model,battery_level,price_per_minute,status
                SC-1,"Model, One",90,,
                """);
        FlatFileItemReader<ScooterCsvRow> reader =
                new ScooterCsvReaderConfiguration().scooterCsvReader(csv.toString());

        reader.open(new ExecutionContext());
        ScooterCsvRow row = reader.read();
        reader.close();

        assertEquals(2, row.lineNumber());
        assertEquals("Model, One", row.model());
        assertEquals("SC-1", row.serialNumber());
        assertEquals("", row.pricePerMinute());
    }
}
