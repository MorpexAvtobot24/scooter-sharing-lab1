package com.course.app.integration.adapter;

import com.course.app.integration.port.EventDeliveryLookupPort;
import com.course.app.integration.port.RiderNotificationPreferencePort;
import com.course.app.integration.port.ScooterAlertSummaryPort;

public interface NotificationQueryAdapter extends
        ScooterAlertSummaryPort,
        RiderNotificationPreferencePort,
        EventDeliveryLookupPort,
        AutoCloseable {

    @Override
    default void close() {
    }
}
