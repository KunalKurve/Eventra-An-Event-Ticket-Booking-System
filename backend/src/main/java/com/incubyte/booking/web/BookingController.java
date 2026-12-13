package com.incubyte.booking.web;

import com.incubyte.booking.domain.Booking;
import com.incubyte.booking.service.BookingService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@RestController
public class BookingController {

    private final BookingService bookingService;

    public BookingController(BookingService bookingService) {
        this.bookingService = bookingService;
    }

    @GetMapping("/api/bookings/me")
    public List<BookingResponse> getCurrentUserBookings(@AuthenticationPrincipal UUID userId) {
        List<BookingResponse> responses = new ArrayList<>();
        for (Booking booking : bookingService.findByUserId(userId)) {
            responses.add(BookingResponse.from(booking));
        }
        return responses;
    }

    @PostMapping("/api/events/{id}/book")
    public ResponseEntity<BookingResponse> book(
            @PathVariable UUID id,
            @AuthenticationPrincipal UUID userId,
            @Valid @RequestBody BookRequest request) {
        Booking booking = bookingService.book(id, userId, request.tickets());
        return ResponseEntity.status(HttpStatus.CREATED).body(BookingResponse.from(booking));
    }

    @PostMapping("/api/bookings/{id}/cancel")
    public ResponseEntity<BookingResponse> cancel(
            @PathVariable UUID id,
            @AuthenticationPrincipal UUID userId) {
        Booking booking = bookingService.cancel(id, userId);
        return ResponseEntity.ok(BookingResponse.from(booking));
    }
}