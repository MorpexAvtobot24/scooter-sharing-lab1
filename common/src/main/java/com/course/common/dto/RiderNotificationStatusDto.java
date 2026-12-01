package com.course.common.dto;

import java.util.UUID;

public record RiderNotificationStatusDto(UUID riderId, boolean notificationsActive, int warningLimit) {
}
