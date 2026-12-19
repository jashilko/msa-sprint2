package com.hotelio.booking.client.dto;

import java.time.LocalDate;

public record PromoCodeResponse(
        String code,
        double discount,
        boolean vipOnly,
        boolean expired,
        LocalDate validUntil,
        String description
) {
}