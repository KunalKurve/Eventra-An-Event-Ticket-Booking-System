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
import java.util.Optional;
import java.util.UUID;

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

    @Transactional
    public Event update(UUID id, EventRequest request) {
        Optional<Event> eventResult = eventRepository.findById(id);
        if (eventResult.isEmpty()) {
            throw new ApiException(HttpStatus.NOT_FOUND, "Event not found");
        }

        Event event = eventResult.get();
        if (eventRepository.existsByEventCodeAndIdNot(request.eventCode(), id)) {
            throw new ApiException(HttpStatus.CONFLICT, "Event code is already in use");
        }

        event.update(
                request.eventCode(),
                request.name(),
                request.venue(),
                request.category(),
                request.dateTime(),
                request.ticketPrice(),
                request.seatsAvailable());
        return eventRepository.save(event);
    }

    @Transactional
    public void delete(UUID id) {
        Optional<Event> eventResult = eventRepository.findById(id);
        if (eventResult.isEmpty()) {
            throw new ApiException(HttpStatus.NOT_FOUND, "Event not found");
        }

        eventRepository.delete(eventResult.get());
    }

    @Transactional
    public Event addSeats(UUID id, int seats) {
        int updatedRows = eventRepository.addSeats(id, seats);
        if (updatedRows == 0) {
            throw new ApiException(HttpStatus.NOT_FOUND, "Event not found");
        }

        Optional<Event> eventResult = eventRepository.findById(id);
        if (eventResult.isEmpty()) {
            throw new ApiException(HttpStatus.NOT_FOUND, "Event not found");
        }
        return eventResult.get();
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