package com.course.app.integration.port;

import com.course.common.dto.RiderNotificationStatusDto;

import java.util.UUID;

public interface RiderNotificationPreferencePort {
    RiderNotificationStatusDto getRiderNotificationStatus(UUID riderId);
}
