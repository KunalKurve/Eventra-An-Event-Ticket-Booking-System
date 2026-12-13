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
import java.util.List;
import java.util.Optional;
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
        Optional<Event> eventResult = eventRepository.findById(eventId);
        if (eventResult.isEmpty()) {
            throw new ApiException(HttpStatus.NOT_FOUND, "Event not found");
        }
        Event event = eventResult.get();
        if (!event.getDateTime().isAfter(LocalDateTime.now())) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Past events cannot be booked");
        }

        Optional<User> userResult = userRepository.findById(userId);
        if (userResult.isEmpty()) {
            throw new ApiException(HttpStatus.NOT_FOUND, "User not found");
        }
        User user = userResult.get();

        int reserved = eventRepository.reserveSeats(eventId, tickets);
        if (reserved == 0) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Not enough seats available");
        }

        BigDecimal totalPrice = event.getTicketPrice()
                .multiply(BigDecimal.valueOf(tickets))
                .setScale(2, RoundingMode.HALF_UP);
        return bookingRepository.save(new Booking(user, event, tickets, totalPrice, BookingStatus.CONFIRMED));
    }

    @Transactional(readOnly = true)
    public List<Booking> findByUserId(UUID userId) {
        return bookingRepository.findByUser_Id(userId);
    }

    @Transactional
    public Booking cancel(UUID bookingId, UUID userId) {
        Optional<Booking> bookingResult = bookingRepository.findById(bookingId);
        if (bookingResult.isEmpty()) {
            throw new ApiException(HttpStatus.NOT_FOUND, "Booking not found");
        }
        Booking booking = bookingResult.get();

        if (!booking.getUser().getId().equals(userId)) {
            throw new ApiException(HttpStatus.FORBIDDEN, "You can only cancel your own booking");
        }
        if (!booking.getEvent().getDateTime().isAfter(LocalDateTime.now())) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Bookings can only be cancelled before the event starts");
        }

        int cancelled = bookingRepository.markCancelled(bookingId);
        if (cancelled == 0) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Booking is already cancelled");
        }

        int restored = eventRepository.addSeats(booking.getEvent().getId(), booking.getTickets());
        if (restored == 0) {
            throw new ApiException(HttpStatus.NOT_FOUND, "Event not found");
        }

        Optional<Booking> cancelledBookingResult = bookingRepository.findById(bookingId);
        if (cancelledBookingResult.isEmpty()) {
            throw new ApiException(HttpStatus.NOT_FOUND, "Booking not found");
        }
        return cancelledBookingResult.get();
    }
}