package com.course.notification;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.context.annotation.Import;

@WebMvcTest(NotificationController.class)
@Import(NotificationEventStore.class)
class NotificationControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void acceptsAndListsScooterEvents() throws Exception {
        String payload = """
                {
                  "eventId": "aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaaa",
                  "scooterId": "11111111-1111-1111-1111-111111111111",
                  "eventType": "LOW_BATTERY",
                  "message": "Scooter moved to maintenance",
                  "occurredAt": "2026-01-01T10:00:00Z"
                }
                """;

        mockMvc.perform(post("/api/notifications")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload))
                .andExpect(status().isAccepted())
                .andExpect(jsonPath("$.eventType").value("LOW_BATTERY"));

        mockMvc.perform(get("/api/notifications"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].message").value("Scooter moved to maintenance"));
    }
}
