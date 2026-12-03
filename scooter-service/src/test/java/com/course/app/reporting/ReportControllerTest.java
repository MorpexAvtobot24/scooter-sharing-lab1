package com.course.app.reporting;

import com.course.app.error.GlobalExceptionHandler;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.servlet.mvc.method.annotation.StreamingResponseBody;

import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(ReportController.class)
@AutoConfigureMockMvc(addFilters = false)
@Import({GlobalExceptionHandler.class, ReportControllerTest.MethodSecurityTestConfiguration.class})
class ReportControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ReportController reportController;

    @MockitoBean
    private ReportingService reportingService;

    @Test
    @WithMockUser(roles = "ADMIN")
    void pdfRenderingFailureReturnsJsonInsteadOfPartialPdf() throws Exception {
        when(reportingService.createAdminFleetReport())
                .thenThrow(new PdfGenerationException("Template failed", new IllegalStateException()));

        mockMvc.perform(get("/api/reports/admin/scooters.pdf"))
                .andExpect(status().isInternalServerError())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.message").value("Не вдалося сформувати PDF-документ"));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void adminPdfLimitReturnsReadableUnprocessableEntity() throws Exception {
        when(reportingService.createAdminFleetReport()).thenThrow(new ReportLimitExceededException(50));

        mockMvc.perform(get("/api/reports/admin/scooters.pdf"))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.message").value(
                        "PDF-звіт обмежено 50 самокатами. Скористайтеся потоковим CSV-експортом."));
    }

    @Test
    @WithMockUser(roles = "USER")
    void nonAdminCannotAccessAdministrativeCsv() throws Exception {
        mockMvc.perform(get("/api/reports/admin/scooters.csv"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void csvEndpointStreamsUtf8CsvWithBom() throws Exception {
        byte[] streamed = "\uFEFFID,Серійний номер\r\n".getBytes(StandardCharsets.UTF_8);
        doAnswer(invocation -> {
            ((java.io.OutputStream) invocation.getArgument(0)).write(streamed);
            return null;
        }).when(reportingService).writeAdminFleetCsv(any());

        StreamingResponseBody body = reportController.getAdminFleetCsv().getBody();
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        body.writeTo(output);

        assertTrue(java.util.Arrays.equals(
                new byte[]{(byte) 0xEF, (byte) 0xBB, (byte) 0xBF},
                java.util.Arrays.copyOf(output.toByteArray(), 3)));
        assertTrue(output.toString(StandardCharsets.UTF_8).contains("Серійний номер"));
    }

    @Test
    @WithMockUser(roles = "USER")
    void passportResponseIdentifiesPersistentCacheHit() throws Exception {
        byte[] pdf = "%PDF-cached".getBytes(StandardCharsets.US_ASCII);
        when(reportingService.getScooterPassport(5L)).thenReturn(new PdfDelivery(
                new GeneratedPdfDocument(
                        "SCOOTER_PASSPORT_5", "scooter-5-passport.pdf", "application/pdf", pdf),
                "HIT"));

        mockMvc.perform(get("/api/reports/passports/5"))
                .andExpect(status().isOk())
                .andExpect(header().string("X-Document-Cache", "HIT"))
                .andExpect(content().bytes(pdf));
    }

    @TestConfiguration
    @EnableMethodSecurity
    static class MethodSecurityTestConfiguration {
    }
}
