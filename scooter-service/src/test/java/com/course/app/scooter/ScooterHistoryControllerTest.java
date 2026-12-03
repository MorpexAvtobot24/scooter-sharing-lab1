package com.course.app.scooter;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Import;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(ScooterHistoryController.class)
@AutoConfigureMockMvc(addFilters = false)
@Import(ScooterHistoryControllerTest.MethodSecurityTestConfiguration.class)
class ScooterHistoryControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ScooterHistoryService historyService;

    @Test
    @WithMockUser(roles = "ADMIN")
    void adminCanReadHistory() throws Exception {
        when(historyService.findHistory(7L)).thenReturn(List.of(
                new ScooterHistoryEntry(3, "MOD", java.time.Instant.parse("2025-01-01T00:00:00Z"),
                        "alice", null)));

        mockMvc.perform(get("/api/scooters/7/history"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].revision").value(3))
                .andExpect(jsonPath("$[0].author").value("alice"));
    }

    @Test
    @WithMockUser(roles = "USER")
    void nonAdminCannotReadHistory() throws Exception {
        mockMvc.perform(get("/api/scooters/7/history"))
                .andExpect(status().isForbidden());
    }

    @TestConfiguration
    @EnableMethodSecurity
    static class MethodSecurityTestConfiguration {
    }
}
