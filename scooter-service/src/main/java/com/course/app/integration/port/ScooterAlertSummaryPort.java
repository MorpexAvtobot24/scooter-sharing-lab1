package com.course.app.integration.port;

import com.course.common.dto.ScooterAlertSummaryDto;

import java.util.UUID;

public interface ScooterAlertSummaryPort {
    ScooterAlertSummaryDto getScooterAlertSummary(UUID scooterId);
}
