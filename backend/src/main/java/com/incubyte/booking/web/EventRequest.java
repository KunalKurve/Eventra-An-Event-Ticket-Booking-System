package com.incubyte.booking.web;

import com.incubyte.booking.domain.EventCategory;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record EventRequest(
        @NotBlank String eventCode,
        @NotBlank String name,
        @NotBlank String venue,
        @NotNull EventCategory category,
        @NotNull @Future LocalDateTime dateTime,
        @NotNull @DecimalMin("0.00") @Digits(integer = 10, fraction = 2) BigDecimal ticketPrice,
        @NotNull @PositiveOrZero Integer seatsAvailable
) {
}