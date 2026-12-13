package com.incubyte.booking.web;

import com.incubyte.booking.BookingApplication;
import com.incubyte.booking.domain.Event;
import com.incubyte.booking.domain.EventCategory;
import com.incubyte.booking.domain.User;
import com.incubyte.booking.domain.UserRole;
import com.incubyte.booking.repository.EventRepository;
import com.incubyte.booking.repository.UserRepository;
import com.incubyte.booking.security.JwtService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(classes = BookingApplication.class)
@AutoConfigureMockMvc
@ActiveProfiles("test")
class BookingControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JwtService jwtService;

    @Autowired
    private EventRepository eventRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Test
    void getCurrentUserBookings_withoutToken_returnsUnauthorized() throws Exception {
        mockMvc.perform(get("/api/bookings/me"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void book_validRequest_returnsCreatedConfirmedBooking() throws Exception {
        User user = userRepository.saveAndFlush(new User(
                "Booking User", "booking-" + UUID.randomUUID() + "@example.com", "hashed-password", UserRole.USER));
        Event event = eventRepository.saveAndFlush(new Event(
                "BOOK-" + UUID.randomUUID(), "Booking Event", "Booking Hall", EventCategory.CONCERT,
                LocalDateTime.now().plusDays(1), new BigDecimal("500.00"), 10));

        mockMvc.perform(post("/api/events/{id}/book", event.getId())
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + jwtService.generateToken(user))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"tickets": 2}
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.tickets").value(2))
                .andExpect(jsonPath("$.status").value("CONFIRMED"));
    }

    @Test
    void book_validRequest_persistsCompleteBookingAndPriceSnapshot() throws Exception {
        User user = userRepository.saveAndFlush(new User(
                "Booking User", "booking-" + UUID.randomUUID() + "@example.com", "hashed-password", UserRole.USER));
        Event event = eventRepository.saveAndFlush(new Event(
                "BOOK-" + UUID.randomUUID(), "Booking Event", "Booking Hall", EventCategory.CONCERT,
                LocalDateTime.now().plusDays(1), new BigDecimal("500.00"), 10));

        mockMvc.perform(post("/api/events/{id}/book", event.getId())
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + jwtService.generateToken(user))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"tickets\": 2}"))
                .andExpect(status().isCreated());

        Map<String, Object> booking = jdbcTemplate.queryForMap(
                "SELECT user_id, event_id, tickets, total_price, booked_at, status FROM bookings WHERE event_id = ?",
                event.getId());

        assertAll(
                () -> assertEquals(user.getId(), booking.get("user_id")),
                () -> assertEquals(event.getId(), booking.get("event_id")),
                () -> assertEquals(2, ((Number) booking.get("tickets")).intValue()),
                () -> assertEquals(new BigDecimal("1000.00"), booking.get("total_price")),
                () -> assertNotNull(booking.get("booked_at")),
                () -> assertEquals("CONFIRMED", booking.get("status")));
    }

    @Test
    void book_afterEventPriceChanges_keepsStoredTotal() throws Exception {
        User user = userRepository.saveAndFlush(new User(
                "Booking User", "booking-" + UUID.randomUUID() + "@example.com", "hashed-password", UserRole.USER));
        Event event = eventRepository.saveAndFlush(new Event(
                "BOOK-" + UUID.randomUUID(), "Booking Event", "Booking Hall", EventCategory.CONCERT,
                LocalDateTime.now().plusDays(1), new BigDecimal("500.00"), 10));

        mockMvc.perform(post("/api/events/{id}/book", event.getId())
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + jwtService.generateToken(user))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"tickets\": 2}"))
                .andExpect(status().isCreated());

        jdbcTemplate.update("UPDATE events SET ticket_price = ? WHERE id = ?", new BigDecimal("800.00"), event.getId());
        BigDecimal storedTotal = jdbcTemplate.queryForObject(
                "SELECT total_price FROM bookings WHERE event_id = ?", BigDecimal.class, event.getId());

        assertEquals(new BigDecimal("1000.00"), storedTotal);
    }

    @Test
    void book_nonPositiveTickets_returnsBadRequestWithoutChangingSeats() throws Exception {
        User user = userRepository.saveAndFlush(new User(
                "Booking User", "booking-" + UUID.randomUUID() + "@example.com", "hashed-password", UserRole.USER));
        Event event = eventRepository.saveAndFlush(new Event(
                "BOOK-" + UUID.randomUUID(), "Booking Event", "Booking Hall", EventCategory.CONCERT,
                LocalDateTime.now().plusDays(1), new BigDecimal("500.00"), 10));
        String authorization = "Bearer " + jwtService.generateToken(user);

        MvcResult zeroTickets = mockMvc.perform(post("/api/events/{id}/book", event.getId())
                        .header(HttpHeaders.AUTHORIZATION, authorization)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"tickets\": 0}"))
                .andReturn();
        MvcResult negativeTickets = mockMvc.perform(post("/api/events/{id}/book", event.getId())
                        .header(HttpHeaders.AUTHORIZATION, authorization)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"tickets\": -1}"))
                .andReturn();

        assertAll(
                () -> assertEquals(400, zeroTickets.getResponse().getStatus()),
                () -> assertEquals(400, negativeTickets.getResponse().getStatus()),
                () -> assertEquals(10, eventRepository.findById(event.getId()).orElseThrow().getSeatsAvailable()));
    }

    @Test
    void book_ticketsExceedingAvailability_returnsBadRequestWithoutChangingSeats() throws Exception {
        User user = userRepository.saveAndFlush(new User(
                "Booking User", "booking-" + UUID.randomUUID() + "@example.com", "hashed-password", UserRole.USER));
        Event event = eventRepository.saveAndFlush(new Event(
                "BOOK-" + UUID.randomUUID(), "Booking Event", "Booking Hall", EventCategory.CONCERT,
                LocalDateTime.now().plusDays(1), new BigDecimal("500.00"), 5));

        mockMvc.perform(post("/api/events/{id}/book", event.getId())
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + jwtService.generateToken(user))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"tickets\": 6}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Not enough seats available"));

        assertEquals(5, eventRepository.findById(event.getId()).orElseThrow().getSeatsAvailable());
    }

    @Test
    void book_pastEvent_returnsBadRequest() throws Exception {
        User user = userRepository.saveAndFlush(new User(
                "Booking User", "booking-" + UUID.randomUUID() + "@example.com", "hashed-password", UserRole.USER));
        UUID eventId = UUID.randomUUID();
        LocalDateTime pastDateTime = LocalDateTime.now().minusDays(1);
        jdbcTemplate.update("""
                        INSERT INTO events (id, event_code, name, venue, category, date_time, ticket_price,
                                            seats_available, created_at)
                        VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)
                        """,
                eventId, "PAST-" + UUID.randomUUID(), "Past Event", "Past Hall", "CONCERT", pastDateTime,
                new BigDecimal("500.00"), 5, LocalDateTime.now().minusDays(2));

        mockMvc.perform(post("/api/events/{id}/book", eventId)
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + jwtService.generateToken(user))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"tickets\": 1}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Past events cannot be booked"));

        assertEquals(5, jdbcTemplate.queryForObject(
                "SELECT seats_available FROM events WHERE id = ?", Integer.class, eventId));
    }

    @Test
    void cancelBooking_validOwner_returnsCancelledBooking() throws Exception {
        User user = userRepository.saveAndFlush(new User(
                "Booking User", "booking-" + UUID.randomUUID() + "@example.com", "hashed-password", UserRole.USER));
        Event event = eventRepository.saveAndFlush(new Event(
                "BOOK-" + UUID.randomUUID(), "Booking Event", "Booking Hall", EventCategory.CONCERT,
                LocalDateTime.now().plusDays(1), new BigDecimal("500.00"), 10));

        mockMvc.perform(post("/api/events/{id}/book", event.getId())
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + jwtService.generateToken(user))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"tickets\": 2}"))
                .andExpect(status().isCreated());

        UUID bookingId = jdbcTemplate.queryForObject(
                "SELECT id FROM bookings WHERE event_id = ?", UUID.class, event.getId());

        mockMvc.perform(post("/api/bookings/{id}/cancel", bookingId)
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + jwtService.generateToken(user)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("CANCELLED"));
    }

    @Test
    void cancelBooking_nonOwner_returnsForbidden() throws Exception {
        User owner = userRepository.saveAndFlush(new User(
                "Booking Owner", "owner-" + UUID.randomUUID() + "@example.com", "hashed-password", UserRole.USER));
        User otherUser = userRepository.saveAndFlush(new User(
                "Other User", "other-" + UUID.randomUUID() + "@example.com", "hashed-password", UserRole.USER));
        Event event = eventRepository.saveAndFlush(new Event(
                "BOOK-" + UUID.randomUUID(), "Booking Event", "Booking Hall", EventCategory.CONCERT,
                LocalDateTime.now().plusDays(1), new BigDecimal("500.00"), 4));

        mockMvc.perform(post("/api/events/{id}/book", event.getId())
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + jwtService.generateToken(owner))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"tickets\": 2}"))
                .andExpect(status().isCreated());

        UUID bookingId = jdbcTemplate.queryForObject(
                "SELECT id FROM bookings WHERE event_id = ?", UUID.class, event.getId());

        mockMvc.perform(post("/api/bookings/{id}/cancel", bookingId)
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + jwtService.generateToken(otherUser)))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.message").value("You can only cancel your own booking"));

        assertEquals("CONFIRMED", jdbcTemplate.queryForObject(
                "SELECT status FROM bookings WHERE id = ?", String.class, bookingId));
        assertEquals(2, eventRepository.findById(event.getId()).orElseThrow().getSeatsAvailable());
    }

    @Test
    void cancelBooking_afterEventStarted_returnsBadRequestWithoutChangingState() throws Exception {
        User user = userRepository.saveAndFlush(new User(
                "Booking User", "booking-" + UUID.randomUUID() + "@example.com", "hashed-password", UserRole.USER));
        Event event = eventRepository.saveAndFlush(new Event(
                "BOOK-" + UUID.randomUUID(), "Booking Event", "Booking Hall", EventCategory.CONCERT,
                LocalDateTime.now().plusDays(1), new BigDecimal("500.00"), 10));

        mockMvc.perform(post("/api/events/{id}/book", event.getId())
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + jwtService.generateToken(user))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"tickets\": 2}"))
                .andExpect(status().isCreated());

        UUID bookingId = jdbcTemplate.queryForObject(
                "SELECT id FROM bookings WHERE event_id = ?", UUID.class, event.getId());
        jdbcTemplate.update("UPDATE events SET date_time = ? WHERE id = ?",
                LocalDateTime.now().minusMinutes(1), event.getId());

        mockMvc.perform(post("/api/bookings/{id}/cancel", bookingId)
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + jwtService.generateToken(user)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Bookings can only be cancelled before the event starts"));

        assertEquals("CONFIRMED", jdbcTemplate.queryForObject(
                "SELECT status FROM bookings WHERE id = ?", String.class, bookingId));
        assertEquals(8, jdbcTemplate.queryForObject(
                "SELECT seats_available FROM events WHERE id = ?", Integer.class, event.getId()));
    }

    @Test
    void cancelBooking_twice_returnsBadRequestOnSecondAttempt() throws Exception {
        User user = userRepository.saveAndFlush(new User(
                "Booking User", "booking-" + UUID.randomUUID() + "@example.com", "hashed-password", UserRole.USER));
        Event event = eventRepository.saveAndFlush(new Event(
                "BOOK-" + UUID.randomUUID(), "Booking Event", "Booking Hall", EventCategory.CONCERT,
                LocalDateTime.now().plusDays(1), new BigDecimal("500.00"), 10));

        mockMvc.perform(post("/api/events/{id}/book", event.getId())
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + jwtService.generateToken(user))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"tickets\": 2}"))
                .andExpect(status().isCreated());

        UUID bookingId = jdbcTemplate.queryForObject(
                "SELECT id FROM bookings WHERE event_id = ?", UUID.class, event.getId());

        mockMvc.perform(post("/api/bookings/{id}/cancel", bookingId)
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + jwtService.generateToken(user)))
                .andExpect(status().isOk());

        mockMvc.perform(post("/api/bookings/{id}/cancel", bookingId)
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + jwtService.generateToken(user)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Booking is already cancelled"));

        assertEquals("CANCELLED", jdbcTemplate.queryForObject(
                "SELECT status FROM bookings WHERE id = ?", String.class, bookingId));
    }

    @Test
    void cancelBooking_restoresExactlyTheBookedSeats() throws Exception {
        User user = userRepository.saveAndFlush(new User(
                "Booking User", "booking-" + UUID.randomUUID() + "@example.com", "hashed-password", UserRole.USER));
        Event event = eventRepository.saveAndFlush(new Event(
                "BOOK-" + UUID.randomUUID(), "Booking Event", "Booking Hall", EventCategory.CONCERT,
                LocalDateTime.now().plusDays(1), new BigDecimal("500.00"), 10));

        mockMvc.perform(post("/api/events/{id}/book", event.getId())
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + jwtService.generateToken(user))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"tickets\": 2}"))
                .andExpect(status().isCreated());

        UUID bookingId = jdbcTemplate.queryForObject(
                "SELECT id FROM bookings WHERE event_id = ?", UUID.class, event.getId());
        assertEquals(8, jdbcTemplate.queryForObject(
                "SELECT seats_available FROM events WHERE id = ?", Integer.class, event.getId()));

        mockMvc.perform(post("/api/bookings/{id}/cancel", bookingId)
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + jwtService.generateToken(user)))
                .andExpect(status().isOk());

        assertEquals(10, jdbcTemplate.queryForObject(
                "SELECT seats_available FROM events WHERE id = ?", Integer.class, event.getId()));
    }

    @Test
    void unmappedRoute_returnsNotFoundWithStandardErrorJson() throws Exception {
        User user = new User("Test User", "test@example.com", "hashed-password", UserRole.USER);
        ReflectionTestUtils.setField(user, "id", UUID.randomUUID());
        String token = jwtService.generateToken(user);

        mockMvc.perform(get("/api/does-not-exist")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.timestamp").exists())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.error").value("Not Found"))
                .andExpect(jsonPath("$.message").isNotEmpty())
                .andExpect(jsonPath("$.path").value("/api/does-not-exist"));
    }

    @Test
    void getCurrentUserBookings_withValidToken_returnsOnlyCallerBookings() throws Exception {
        User user = userRepository.saveAndFlush(new User(
                "Test User", "test-" + UUID.randomUUID() + "@example.com", "hashed-password", UserRole.USER));
        User otherUser = userRepository.saveAndFlush(new User(
                "Other User", "other-" + UUID.randomUUID() + "@example.com", "hashed-password", UserRole.USER));
        Event userEvent = eventRepository.saveAndFlush(new Event(
                "BOOK-" + UUID.randomUUID(), "User Event", "User Hall", EventCategory.CONCERT,
                LocalDateTime.now().plusDays(1), new BigDecimal("500.00"), 10));
        Event otherEvent = eventRepository.saveAndFlush(new Event(
                "BOOK-" + UUID.randomUUID(), "Other Event", "Other Hall", EventCategory.CONCERT,
                LocalDateTime.now().plusDays(1), new BigDecimal("500.00"), 10));

        mockMvc.perform(post("/api/events/{id}/book", userEvent.getId())
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + jwtService.generateToken(user))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"tickets\": 2}"))
                .andExpect(status().isCreated());
        mockMvc.perform(post("/api/events/{id}/book", otherEvent.getId())
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + jwtService.generateToken(otherUser))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"tickets\": 1}"))
                .andExpect(status().isCreated());

        mockMvc.perform(get("/api/bookings/me")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + jwtService.generateToken(user)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].eventId", is(userEvent.getId().toString())))
                .andExpect(jsonPath("$[0].tickets", is(2)))
                .andExpect(jsonPath("$[0].status", is("CONFIRMED")));
    }
}