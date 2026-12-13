package com.incubyte.booking.service;

import com.incubyte.booking.domain.Event;
import com.incubyte.booking.exception.ApiException;
import com.incubyte.booking.repository.EventRepository;
import com.incubyte.booking.web.EventRequest;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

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
}