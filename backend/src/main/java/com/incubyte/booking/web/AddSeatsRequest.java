package com.incubyte.booking.web;

import jakarta.validation.constraints.Positive;

public record AddSeatsRequest(@Positive int seats) {
}