package com.course.common.dto;

import java.util.UUID;

public record ScooterAlertSummaryDto(UUID scooterId, long alertCount, String status) {
}
