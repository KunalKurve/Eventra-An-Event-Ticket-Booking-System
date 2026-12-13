package com.incubyte.booking.web;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record BookRequest(
        @NotNull @Positive Integer tickets) {
}