package com.incubyte.booking.service;

import com.incubyte.booking.domain.Booking;
import com.incubyte.booking.domain.BookingStatus;
import com.incubyte.booking.domain.Event;
import com.incubyte.booking.domain.User;
import com.incubyte.booking.exception.ApiException;
import com.incubyte.booking.repository.BookingRepository;
import com.incubyte.booking.repository.EventRepository;
import com.incubyte.booking.repository.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.UUID;

@Service
public class BookingService {

    private final BookingRepository bookingRepository;
    private final EventRepository eventRepository;
    private final UserRepository userRepository;

    public BookingService(BookingRepository bookingRepository, EventRepository eventRepository,
                          UserRepository userRepository) {
        this.bookingRepository = bookingRepository;
        this.eventRepository = eventRepository;
        this.userRepository = userRepository;
    }

    @Transactional
    public Booking book(UUID eventId, UUID userId, int tickets) {
        Event event = eventRepository.findById(eventId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Event not found"));
        if (!event.getDateTime().isAfter(LocalDateTime.now())) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Past events cannot be booked");
        }

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "User not found"));

        int reserved = eventRepository.reserveSeats(eventId, tickets);
        if (reserved == 0) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Not enough seats available");
        }

        BigDecimal totalPrice = event.getTicketPrice()
                .multiply(BigDecimal.valueOf(tickets))
                .setScale(2, RoundingMode.HALF_UP);
        return bookingRepository.save(new Booking(user, event, tickets, totalPrice, BookingStatus.CONFIRMED));
    }
}