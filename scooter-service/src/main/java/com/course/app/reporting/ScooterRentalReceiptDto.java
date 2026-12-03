package com.course.app.reporting;

import java.math.BigDecimal;

public record ScooterRentalReceiptDto(
        String documentNumber,
        String issuedAt,
        String scooterSerialNumber,
        String scooterModel,
        int rentalMinutes,
        String rentalDescription,
        BigDecimal pricePerMinute,
        BigDecimal subtotal,
        BigDecimal discountPercent,
        BigDecimal discountAmount,
        BigDecimal total
) {
}
