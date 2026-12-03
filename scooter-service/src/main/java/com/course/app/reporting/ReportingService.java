package com.course.app.reporting;

import com.course.app.scooter.Scooter;
import com.course.app.scooter.ScooterDto;
import com.course.app.scooter.ScooterMapper;
import com.course.app.scooter.ScooterNotFoundException;
import com.course.app.scooter.ScooterRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowCallbackHandler;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.IOException;
import java.io.OutputStream;
import java.io.OutputStreamWriter;
import java.io.UncheckedIOException;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;
import java.util.Map;

@Service
public class ReportingService {

    private static final String PDF_CONTENT_TYPE = "application/pdf";
    private static final ZoneId KYIV = ZoneId.of("Europe/Kyiv");
    private static final DateTimeFormatter KYIV_DATE_TIME =
            DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm:ss z", Locale.forLanguageTag("uk-UA"))
                    .withZone(KYIV);

    private final ScooterRepository scooterRepository;
    private final ScooterMapper scooterMapper;
    private final PdfDocumentRenderer pdfRenderer;
    private final GeneratedPdfDocumentRepository documentRepository;
    private final JdbcTemplate jdbcTemplate;
    private final Clock clock;
    private final int adminPdfMaxRecords;

    public ReportingService(
            ScooterRepository scooterRepository,
            ScooterMapper scooterMapper,
            PdfDocumentRenderer pdfRenderer,
            GeneratedPdfDocumentRepository documentRepository,
            JdbcTemplate jdbcTemplate,
            Clock clock,
            @Value("${app.reporting.admin-pdf-max-records:50}") int adminPdfMaxRecords) {
        this.scooterRepository = scooterRepository;
        this.scooterMapper = scooterMapper;
        this.pdfRenderer = pdfRenderer;
        this.documentRepository = documentRepository;
        this.jdbcTemplate = jdbcTemplate;
        this.clock = clock;
        this.adminPdfMaxRecords = adminPdfMaxRecords;
    }

    @Transactional(readOnly = true)
    public byte[] createRentalReceipt(long scooterId) {
        ScooterDto scooter = scooterMapper.toDto(findScooter(scooterId));
        Instant issuedAt = clock.instant();
        int rentalMinutes = 60;
        BigDecimal subtotal = scooter.pricePerMinute().multiply(BigDecimal.valueOf(rentalMinutes))
                .setScale(2, java.math.RoundingMode.HALF_UP);
        BigDecimal discountPercent = new BigDecimal("10.00");
        BigDecimal discountAmount = subtotal.multiply(discountPercent)
                .divide(new BigDecimal("100"), 2, java.math.RoundingMode.HALF_UP);
        ScooterRentalReceiptDto receipt = new ScooterRentalReceiptDto(
                "RENTAL-" + scooter.serialNumber() + "-" + issuedAt.toEpochMilli(),
                formatKyiv(issuedAt),
                scooter.serialNumber(),
                scooter.model(),
                rentalMinutes,
                "Демонстраційний розрахунок оренди",
                scooter.pricePerMinute(),
                subtotal,
                discountPercent,
                discountAmount,
                subtotal.subtract(discountAmount));
        return pdfRenderer.render("receipt.ftlh", Map.of("receipt", receipt));
    }

    @Transactional(readOnly = true)
    public byte[] createAdminFleetReport() {
        long count = scooterRepository.count();
        if (count > adminPdfMaxRecords) {
            throw new ReportLimitExceededException(adminPdfMaxRecords);
        }
        List<ScooterDto> scooters = scooterRepository.findAll(
                        PageRequest.of(0, adminPdfMaxRecords + 1, Sort.by("id")))
                .getContent()
                .stream()
                .map(scooterMapper::toDto)
                .toList();
        if (scooters.size() > adminPdfMaxRecords) {
            throw new ReportLimitExceededException(adminPdfMaxRecords);
        }
        return pdfRenderer.render("admin-fleet-report.ftlh", Map.of(
                "scooters", scooters,
                "generatedAt", formatKyiv(clock.instant())));
    }

    @Transactional(readOnly = true)
    public void writeAdminFleetCsv(OutputStream outputStream) throws IOException {
        outputStream.write(new byte[]{(byte) 0xEF, (byte) 0xBB, (byte) 0xBF});
        OutputStreamWriter writer = new OutputStreamWriter(outputStream, StandardCharsets.UTF_8);
        writer.write("ID,Серійний номер,Модель,Рівень заряду,Тариф за хвилину,Статус\r\n");
        RowCallbackHandler rowWriter = resultSet -> {
            try {
                writer.write(Long.toString(resultSet.getLong("id")));
                writer.write(',');
                writeCsvField(writer, resultSet.getString("serial_number"));
                writer.write(',');
                writeCsvField(writer, resultSet.getString("model"));
                writer.write(',');
                writer.write(Integer.toString(resultSet.getInt("battery_level")));
                writer.write(',');
                writer.write(resultSet.getBigDecimal("price_per_minute").toPlainString());
                writer.write(',');
                writeCsvField(writer, resultSet.getString("status"));
                writer.write("\r\n");
            } catch (IOException exception) {
                throw new UncheckedIOException(exception);
            }
        };
        jdbcTemplate.query(connection -> {
            var statement = connection.prepareStatement("""
                    SELECT id, serial_number, model, battery_level, price_per_minute, status
                    FROM scooters ORDER BY id
                    """);
            statement.setFetchSize(500);
            return statement;
        }, rowWriter);
        writer.flush();
    }

    @Transactional
    public PdfDelivery getScooterPassport(long scooterId) {
        String documentKey = "SCOOTER_PASSPORT_" + scooterId;
        var cached = documentRepository.findByKey(documentKey);
        if (cached.isPresent()) {
            return new PdfDelivery(cached.get(), "HIT");
        }

        ScooterDto scooter = scooterMapper.toDto(findScooter(scooterId));
        Instant issuedAt = clock.instant();
        ScooterPassportDto passport = new ScooterPassportDto(
                documentKey,
                formatKyiv(issuedAt),
                scooter.serialNumber(),
                scooter.model(),
                scooter.batteryLevel(),
                scooter.status().name());
        byte[] content = pdfRenderer.render("scooter-passport.ftlh", Map.of("passport", passport));
        GeneratedPdfDocument generated = new GeneratedPdfDocument(
                documentKey,
                "scooter-" + scooterId + "-passport.pdf",
                PDF_CONTENT_TYPE,
                content);
        if (documentRepository.insertIfAbsent(generated) > 0) {
            return new PdfDelivery(generated, "GENERATED");
        }
        GeneratedPdfDocument concurrentResult = documentRepository.findByKey(documentKey)
                .orElseThrow(() -> new IllegalStateException(
                        "PDF passport was not available after the save operation"));
        return new PdfDelivery(concurrentResult, "HIT");
    }

    private Scooter findScooter(long scooterId) {
        return scooterRepository.findById(scooterId)
                .orElseThrow(() -> new ScooterNotFoundException(scooterId));
    }

    private static String formatKyiv(Instant instant) {
        return KYIV_DATE_TIME.format(instant);
    }

    private static void writeCsvField(OutputStreamWriter writer, String value) throws IOException {
        String safe = value == null ? "" : value;
        writer.write('"');
        writer.write(safe.replace("\"", "\"\""));
        writer.write('"');
    }
}
