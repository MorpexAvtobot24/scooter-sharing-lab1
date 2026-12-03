package com.course.app.reporting;

import com.course.app.scooter.Scooter;
import com.course.app.scooter.ScooterDto;
import com.course.app.scooter.ScooterMapper;
import com.course.app.scooter.ScooterRepository;
import com.course.app.scooter.ScooterStatus;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.PreparedStatementCreator;
import org.springframework.jdbc.core.RowCallbackHandler;

import java.io.ByteArrayOutputStream;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ReportingServiceTest {

    @Mock
    private ScooterRepository scooterRepository;
    @Mock
    private ScooterMapper scooterMapper;
    @Mock
    private PdfDocumentRenderer pdfRenderer;
    @Mock
    private GeneratedPdfDocumentRepository documentRepository;
    @Mock
    private JdbcTemplate jdbcTemplate;

    private ReportingService service(int maxRecords) {
        return new ReportingService(
                scooterRepository,
                scooterMapper,
                pdfRenderer,
                documentRepository,
                jdbcTemplate,
                Clock.fixed(Instant.parse("2026-12-03T21:00:00Z"), ZoneOffset.UTC),
                maxRecords);
    }

    @Test
    void adminPdfReportRejectsMoreThanConfiguredMaximum() {
        when(scooterRepository.count()).thenReturn(51L);

        assertThrows(ReportLimitExceededException.class, () -> service(50).createAdminFleetReport());

        verify(scooterRepository, never()).findAll(any(Pageable.class));
    }

    @Test
    void adminCsvIsStreamedWithUtf8BomAndEscapedRows() throws Exception {
        Connection connection = mock(Connection.class);
        PreparedStatement statement = mock(PreparedStatement.class);
        ResultSet resultSet = mock(ResultSet.class);
        when(connection.prepareStatement(any(String.class))).thenReturn(statement);
        when(resultSet.getLong("id")).thenReturn(7L);
        when(resultSet.getString("serial_number")).thenReturn("SC-7");
        when(resultSet.getString("model")).thenReturn("Модель, \"А\"");
        when(resultSet.getInt("battery_level")).thenReturn(95);
        when(resultSet.getBigDecimal("price_per_minute")).thenReturn(new BigDecimal("0.25"));
        when(resultSet.getString("status")).thenReturn("AVAILABLE");
        doAnswer(invocation -> {
            PreparedStatementCreator creator = invocation.getArgument(0);
            RowCallbackHandler callback = invocation.getArgument(1);
            creator.createPreparedStatement(connection);
            callback.processRow(resultSet);
            return null;
        }).when(jdbcTemplate).query(any(PreparedStatementCreator.class), any(RowCallbackHandler.class));
        ByteArrayOutputStream output = new ByteArrayOutputStream();

        service(50).writeAdminFleetCsv(output);

        byte[] bytes = output.toByteArray();
        assertArrayEquals(new byte[]{(byte) 0xEF, (byte) 0xBB, (byte) 0xBF},
                java.util.Arrays.copyOf(bytes, 3));
        String csv = output.toString(java.nio.charset.StandardCharsets.UTF_8);
        org.junit.jupiter.api.Assertions.assertTrue(csv.contains("\"Модель, \"\"А\"\"\""));
        verify(statement).setFetchSize(500);
    }

    @Test
    void passportIsSavedOnFirstCallAndServedFromDatabaseOnNextCall() {
        Scooter scooter = new Scooter();
        scooter.setSerialNumber("SC-9");
        scooter.setModel("Модель");
        scooter.setBatteryLevel(90);
        scooter.setPricePerMinute(new BigDecimal("0.25"));
        scooter.setStatus(ScooterStatus.AVAILABLE);
        ScooterDto dto = new ScooterDto(9L, "SC-9", "Модель", 90,
                new BigDecimal("0.25"), ScooterStatus.AVAILABLE);
        byte[] content = "%PDF-test".getBytes(java.nio.charset.StandardCharsets.US_ASCII);
        GeneratedPdfDocument saved = new GeneratedPdfDocument(
                "SCOOTER_PASSPORT_9", "scooter-9-passport.pdf", "application/pdf", content);
        when(documentRepository.findByKey("SCOOTER_PASSPORT_9"))
                .thenReturn(Optional.empty(), Optional.of(saved));
        when(scooterRepository.findById(9L)).thenReturn(Optional.of(scooter));
        when(scooterMapper.toDto(scooter)).thenReturn(dto);
        when(pdfRenderer.render(any(String.class), any())).thenReturn(content);
        when(documentRepository.insertIfAbsent(any())).thenReturn(1);

        PdfDelivery generated = service(50).getScooterPassport(9L);
        PdfDelivery cached = service(50).getScooterPassport(9L);

        assertEquals("GENERATED", generated.cacheStatus());
        assertEquals("HIT", cached.cacheStatus());
        assertArrayEquals(content, generated.document().pdfContent());
        assertArrayEquals(content, cached.document().pdfContent());
        verify(pdfRenderer).render(any(String.class), any());
        verify(documentRepository).insertIfAbsent(any());
    }
}
