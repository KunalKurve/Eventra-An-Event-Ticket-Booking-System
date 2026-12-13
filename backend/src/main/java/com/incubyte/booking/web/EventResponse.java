package com.incubyte.booking.web;

import com.incubyte.booking.domain.Event;
import com.incubyte.booking.domain.EventCategory;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

public record EventResponse(
        UUID id,
        String eventCode,
        String name,
        String venue,
        EventCategory category,
        LocalDateTime dateTime,
        BigDecimal ticketPrice,
        int seatsAvailable,
        LocalDateTime createdAt
) {
    public static EventResponse from(Event event) {
        return new EventResponse(
                event.getId(),
                event.getEventCode(),
                event.getName(),
                event.getVenue(),
                event.getCategory(),
                event.getDateTime(),
                event.getTicketPrice(),
                event.getSeatsAvailable(),
                event.getCreatedAt());
    }
}