package com.course.common.dto;

import java.time.Instant;
import java.util.UUID;

public record EventDeliveryReceiptDto(
        UUID eventId,
        String deliveryStatus,
        Instant deliveredAt,
        String message) {
}
