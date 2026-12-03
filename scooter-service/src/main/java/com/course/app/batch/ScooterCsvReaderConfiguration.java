package com.course.app.batch;

import org.springframework.batch.core.configuration.annotation.StepScope;
import org.springframework.batch.item.file.FlatFileItemReader;
import org.springframework.batch.item.file.LineMapper;
import org.springframework.batch.item.file.mapping.FieldSetMapper;
import org.springframework.batch.item.file.transform.DelimitedLineTokenizer;
import org.springframework.batch.item.file.transform.FieldSet;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.FileSystemResource;


@Configuration
public class ScooterCsvReaderConfiguration {

    @Bean
    @StepScope
    public FlatFileItemReader<ScooterCsvRow> scooterCsvReader(
            @Value("#{jobParameters['filePath']}") String filePath) {
        DelimitedLineTokenizer tokenizer = new DelimitedLineTokenizer();
        tokenizer.setNames("serial_number", "model", "battery_level", "price_per_minute", "status");
        tokenizer.setStrict(false);

        FieldSetMapper<ScooterCsvRow> mapper = fieldSet -> new ScooterCsvRow(
                0,
                fieldSet.readString("serial_number"),
                fieldSet.readString("model"),
                fieldSet.readString("battery_level"),
                fieldSet.readString("price_per_minute"),
                fieldSet.readString("status"));
        LineMapper<ScooterCsvRow> lineMapper = (line, number) -> {
            int currentLine = number;
            try {
                FieldSet fieldSet = tokenizer.tokenize(line);
                ScooterCsvRow parsed = mapper.mapFieldSet(fieldSet);
                return new ScooterCsvRow(
                        currentLine,
                        parsed.serialNumber(),
                        parsed.model(),
                        parsed.batteryLevel(),
                        parsed.pricePerMinute(),
                        parsed.status());
            } catch (RuntimeException exception) {
                throw new InvalidCsvRowException("Line " + currentLine + ": malformed CSV row", exception);
            }
        };

        FlatFileItemReader<ScooterCsvRow> reader = new FlatFileItemReader<>();
        reader.setName("scooterCsvReader");
        reader.setResource(new FileSystemResource(filePath));
        reader.setLinesToSkip(1);
        reader.setLineMapper(lineMapper);
        reader.setSaveState(true);
        return reader;
    }
}
