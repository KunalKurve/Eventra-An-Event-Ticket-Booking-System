package com.incubyte.booking.service;

import com.incubyte.booking.domain.Event;
import com.incubyte.booking.domain.EventCategory;
import com.incubyte.booking.exception.ApiException;
import com.incubyte.booking.repository.EventRepository;
import com.incubyte.booking.web.EventRequest;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class EventService {

    private final EventRepository eventRepository;

    public EventService(EventRepository eventRepository) {
        this.eventRepository = eventRepository;
    }

    @Transactional
    public Event create(EventRequest request) {
        if (eventRepository.existsByEventCode(request.eventCode())) {
            throw new ApiException(HttpStatus.CONFLICT, "Event code is already in use");
        }

        Event event = new Event(
                request.eventCode(),
                request.name(),
                request.venue(),
                request.category(),
                request.dateTime(),
                request.ticketPrice(),
                request.seatsAvailable());
        return eventRepository.save(event);
    }

    @Transactional(readOnly = true)
    public List<Event> listUpcoming() {
        return eventRepository.findByDateTimeAfter(LocalDateTime.now());
    }

    @Transactional(readOnly = true)
    public List<Event> search(
            String name,
            String venue,
            EventCategory category,
            LocalDateTime startDateTime,
            LocalDateTime endDateTime,
            BigDecimal minPrice,
            BigDecimal maxPrice) {
        return eventRepository.searchUpcomingByNameAndVenue(
                LocalDateTime.now(), name, venue, category, startDateTime, endDateTime, minPrice, maxPrice);
    }
}