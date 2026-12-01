package com.course.notification;

import com.course.common.dto.RiderNotificationStatusDto;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.hamcrest.Matchers.hasItem;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.context.annotation.Import;

import java.util.UUID;

@WebMvcTest(NotificationController.class)
@Import(NotificationEventStore.class)
class NotificationControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private NotificationEventStore eventStore;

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
                .andExpect(jsonPath("$[*].message").value(hasItem("Scooter moved to maintenance")));
    }

    @Test
    void notificationQueriesReturnDataOrNotFound() throws Exception {
        UUID scooterId = UUID.randomUUID();
        UUID eventId = UUID.randomUUID();
        mockMvc.perform(post("/api/notifications")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "eventId": "%s",
                                  "scooterId": "%s",
                                  "eventType": "LOW_BATTERY_MAINTENANCE",
                                  "message": "Battery depleted",
                                  "occurredAt": "2026-01-01T10:00:00Z"
                                }
                                """.formatted(eventId, scooterId)))
                .andExpect(status().isAccepted());

        mockMvc.perform(get("/api/notifications/scooters/{id}/alerts", scooterId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.alertCount").value(1))
                .andExpect(jsonPath("$.status").value("LOW_BATTERY_MAINTENANCE"));

        mockMvc.perform(get("/api/notifications/events/{id}/receipt", eventId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.deliveryStatus").value("DELIVERED"))
                .andExpect(jsonPath("$.message").value("Battery depleted"));

        UUID riderId = UUID.randomUUID();
        mockMvc.perform(get("/api/notifications/riders/{id}/status", riderId))
                .andExpect(status().isNotFound());

        eventStore.putRiderNotificationStatus(new RiderNotificationStatusDto(riderId, true, 3));
        mockMvc.perform(get("/api/notifications/riders/{id}/status", riderId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.notificationsActive").value(true))
                .andExpect(jsonPath("$.warningLimit").value(3));

        mockMvc.perform(get("/api/notifications/scooters/{id}/alerts", UUID.randomUUID()))
                .andExpect(status().isNotFound());
        mockMvc.perform(get("/api/notifications/events/{id}/receipt", UUID.randomUUID()))
                .andExpect(status().isNotFound());
    }
}
