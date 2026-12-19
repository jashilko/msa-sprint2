package com.hotelio.events;

import java.time.Instant;

public record BookingCreatedEvent(
        Long bookingId,
        String userId,
        String hotelId,
        String promoCode,
        Double discountPercent,
        Double price,
        Instant createdAt
) {}