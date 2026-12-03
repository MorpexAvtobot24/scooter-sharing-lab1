package com.course.app.batch;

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
import org.springframework.mock.web.MockMultipartFile;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(ScooterImportController.class)
@AutoConfigureMockMvc(addFilters = false)
@Import({GlobalExceptionHandler.class, ScooterImportControllerTest.MethodSecurityTestConfiguration.class})
class ScooterImportControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ScooterImportService importService;

    @Test
    @WithMockUser(roles = "ADMIN")
    void forceImportReturnsAcceptedAndExecutionId() throws Exception {
        when(importService.submit(any(), eq(true))).thenReturn(new ScooterImportSubmission(17L));

        mockMvc.perform(multipart("/api/imports/scooters")
                        .file(csv("scooters.csv"))
                        .param("force", "true"))
                .andExpect(status().isAccepted())
                .andExpect(jsonPath("$.executionId").value(17));

        verify(importService).submit(any(), eq(true));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void duplicateImportReturnsConflict() throws Exception {
        when(importService.submit(any(), eq(false))).thenThrow(new DuplicateImportException("scooters.csv"));

        mockMvc.perform(multipart("/api/imports/scooters").file(csv("scooters.csv")))
                .andExpect(status().isConflict());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void unsafePathReturnsBadRequest() throws Exception {
        when(importService.submit(any(), eq(false))).thenThrow(new IllegalArgumentException("Unsafe file name"));

        mockMvc.perform(multipart("/api/imports/scooters").file(csv("../scooters.csv")))
                .andExpect(status().isBadRequest());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void statusEndpointReturnsBatchCounts() throws Exception {
        when(importService.findStatus(17L)).thenReturn(new ScooterImportStatus(17, "COMPLETED", 8, 3, 4, 1));

        mockMvc.perform(get("/api/imports/scooters/17"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("COMPLETED"))
                .andExpect(jsonPath("$.readCount").value(8))
                .andExpect(jsonPath("$.filterCount").value(4))
                .andExpect(jsonPath("$.skipCount").value(1));
    }

    private static MockMultipartFile csv(String filename) {
        return new MockMultipartFile("file", filename, MediaType.TEXT_PLAIN_VALUE, "data".getBytes());
    }

    @TestConfiguration
    @EnableMethodSecurity
    static class MethodSecurityTestConfiguration {
    }
}
