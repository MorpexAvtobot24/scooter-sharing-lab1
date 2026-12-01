package com.course.app.integration.port;

import com.course.common.dto.EventDeliveryReceiptDto;

import java.util.UUID;

public interface EventDeliveryLookupPort {
    EventDeliveryReceiptDto getEventDeliveryReceipt(UUID eventId);
}
