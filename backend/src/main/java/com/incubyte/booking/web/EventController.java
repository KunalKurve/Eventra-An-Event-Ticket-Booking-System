package com.incubyte.booking.web;

import com.incubyte.booking.domain.Event;
import com.incubyte.booking.service.EventService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/events")
public class EventController {

    private final EventService eventService;

    public EventController(EventService eventService) {
        this.eventService = eventService;
    }

    @PostMapping
    public ResponseEntity<EventResponse> create(@Valid @RequestBody EventRequest request) {
        Event event = eventService.create(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(EventResponse.from(event));
    }

    @GetMapping
    public List<EventResponse> listUpcoming() {
        return eventService.listUpcoming().stream()
                .map(EventResponse::from)
                .toList();
    }

    @GetMapping("/search")
    public List<EventResponse> search(
            @RequestParam(required = false) String name,
            @RequestParam(required = false) String venue) {
        return eventService.search(name, venue).stream()
                .map(EventResponse::from)
                .toList();
    }
}