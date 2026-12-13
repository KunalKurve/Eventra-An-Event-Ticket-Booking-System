package com.incubyte.booking.web;

import com.incubyte.booking.domain.Booking;
import com.incubyte.booking.domain.BookingStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

public record BookingResponse(
        UUID id,
        UUID eventId,
        int tickets,
        BigDecimal totalPrice,
        LocalDateTime bookedAt,
        BookingStatus status) {

    public static BookingResponse from(Booking booking) {
        return new BookingResponse(
                booking.getId(),
                booking.getEvent().getId(),
                booking.getTickets(),
                booking.getTotalPrice(),
                booking.getBookedAt(),
                booking.getStatus());
    }
}