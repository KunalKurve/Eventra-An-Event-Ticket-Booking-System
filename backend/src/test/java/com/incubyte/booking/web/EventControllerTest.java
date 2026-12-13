package com.incubyte.booking.web;

import com.incubyte.booking.BookingApplication;
import com.incubyte.booking.domain.Event;
import com.incubyte.booking.domain.EventCategory;
import com.incubyte.booking.domain.User;
import com.incubyte.booking.domain.UserRole;
import com.incubyte.booking.repository.EventRepository;
import com.incubyte.booking.security.JwtService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.jdbc.core.JdbcTemplate;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.sql.Timestamp;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(classes = BookingApplication.class)
@AutoConfigureMockMvc
@ActiveProfiles("test")
class EventControllerTest {

    private static final String EVENT_REQUEST = """
            {
              "eventCode": "CONCERT-001",
              "name": "Test Concert",
              "venue": "Test Hall",
              "category": "CONCERT",
              "dateTime": "2099-06-01T19:00:00",
              "ticketPrice": 500.00,
              "seatsAvailable": 100
            }
            """;

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JwtService jwtService;

    @Autowired
    private EventRepository eventRepository;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Test
    void createEvent_userForbidden_adminCreated() {
        String userToken = tokenFor(UserRole.USER);
        String adminToken = tokenFor(UserRole.ADMIN);

        assertAll(
                () -> mockMvc.perform(post("/api/events")
                                .header(HttpHeaders.AUTHORIZATION, "Bearer " + userToken)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(EVENT_REQUEST))
                        .andExpect(status().isForbidden()),
                () -> mockMvc.perform(post("/api/events")
                                .header(HttpHeaders.AUTHORIZATION, "Bearer " + adminToken)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(EVENT_REQUEST))
                        .andExpect(status().isCreated())
        );
    }

    @Test
    void updateEvent_adminUpdatesEvent() throws Exception {
        Event event = eventRepository.saveAndFlush(new Event(
                "UPDATE-" + UUID.randomUUID(), "Old Event", "Old Hall", EventCategory.CONCERT,
                LocalDateTime.now().plusDays(1), new BigDecimal("100.00"), 10));
        String updatedCode = "UPDATED-" + UUID.randomUUID();
        LocalDateTime updatedDateTime = LocalDateTime.now().plusDays(3).withNano(0);
        String request = """
                {
                  "eventCode": "%s",
                  "name": "Updated Event",
                  "venue": "Updated Hall",
                  "category": "SPORTS",
                  "dateTime": "%s",
                  "ticketPrice": 750.25,
                  "seatsAvailable": 25
                }
                """.formatted(updatedCode, updatedDateTime);

        mockMvc.perform(put("/api/events/{id}", event.getId())
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + tokenFor(UserRole.ADMIN))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(request))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id", is(event.getId().toString())))
                .andExpect(jsonPath("$.eventCode", is(updatedCode)))
                .andExpect(jsonPath("$.name", is("Updated Event")))
                .andExpect(jsonPath("$.venue", is("Updated Hall")))
                .andExpect(jsonPath("$.category", is("SPORTS")))
                .andExpect(jsonPath("$.ticketPrice", is(750.25)))
                .andExpect(jsonPath("$.seatsAvailable", is(25)));
    }

    @Test
    void updateEvent_duplicateEventCode_returnsConflictWithoutChangingEventCode() throws Exception {
        String duplicateCode = "DUPLICATE-" + UUID.randomUUID();
        Event existingEvent = eventRepository.saveAndFlush(new Event(
                duplicateCode, "Existing Event", "Existing Hall", EventCategory.CONCERT,
                LocalDateTime.now().plusDays(1), new BigDecimal("100.00"), 10));
        String originalEventCode = "UPDATE-" + UUID.randomUUID();
        Event eventToUpdate = eventRepository.saveAndFlush(new Event(
                originalEventCode, "Update Event", "Update Hall", EventCategory.CONCERT,
                LocalDateTime.now().plusDays(2), new BigDecimal("200.00"), 20));
        String request = """
                {
                  "eventCode": "%s",
                  "name": "Replacement Event",
                  "venue": "Replacement Hall",
                  "category": "SPORTS",
                  "dateTime": "2099-06-01T19:00:00",
                  "ticketPrice": 300.00,
                  "seatsAvailable": 30
                }
                """.formatted(duplicateCode);
        String adminToken = tokenFor(UserRole.ADMIN);

        mockMvc.perform(post("/api/events")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(request))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value("Event code is already in use"));

        mockMvc.perform(put("/api/events/{id}", eventToUpdate.getId())
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(request))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value("Event code is already in use"));

        assertEquals(originalEventCode, jdbcTemplate.queryForObject(
                "SELECT event_code FROM events WHERE id = ?", String.class, eventToUpdate.getId()));
        assertEquals(duplicateCode, jdbcTemplate.queryForObject(
                "SELECT event_code FROM events WHERE id = ?", String.class, existingEvent.getId()));
    }

    @Test
    void deleteEvent_adminDeletesEvent() throws Exception {
        Event event = eventRepository.saveAndFlush(new Event(
                "DELETE-" + UUID.randomUUID(), "Delete Event", "Delete Hall", EventCategory.CONCERT,
                LocalDateTime.now().plusDays(1), new BigDecimal("100.00"), 10));

        mockMvc.perform(delete("/api/events/{id}", event.getId())
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + tokenFor(UserRole.ADMIN)))
                .andExpect(status().isNoContent());

        assertFalse(eventRepository.existsById(event.getId()));
    }

    @Test
    void addSeats_userForbidden_adminAddsRequestedSeats() throws Exception {
        Event event = eventRepository.saveAndFlush(new Event(
                "SEATS-" + UUID.randomUUID(), "Seats Event", "Seats Hall", EventCategory.CONCERT,
                LocalDateTime.now().plusDays(1), new BigDecimal("100.00"), 10));
        String request = "{\"seats\": 5}";

        mockMvc.perform(post("/api/events/{id}/add-seats", event.getId())
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + tokenFor(UserRole.USER))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(request))
                .andExpect(status().isForbidden());

        assertEquals(10, jdbcTemplate.queryForObject(
                "SELECT seats_available FROM events WHERE id = ?", Integer.class, event.getId()));

        mockMvc.perform(post("/api/events/{id}/add-seats", event.getId())
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + tokenFor(UserRole.ADMIN))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(request))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.seatsAvailable", is(15)));

        assertEquals(15, jdbcTemplate.queryForObject(
                "SELECT seats_available FROM events WHERE id = ?", Integer.class, event.getId()));
    }

    @Test
    void listEvents_returnsOnlyFutureEvents() throws Exception {
        clearBookingsAndEvents();
        jdbcTemplate.update("""
                        INSERT INTO events (id, event_code, name, venue, category, date_time,
                                            ticket_price, seats_available, created_at)
                        VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)
                        """,
                UUID.randomUUID(), "PAST-001", "Past Event", "Old Hall", "CONCERT",
                Timestamp.valueOf(LocalDateTime.now().minusDays(1)), new BigDecimal("25.00"), 10,
                Timestamp.valueOf(LocalDateTime.now()));
        eventRepository.saveAndFlush(new Event(
                "FUTURE-001", "Future Event", "New Hall", EventCategory.CONCERT,
                LocalDateTime.now().plusDays(1), new BigDecimal("30.00"), 20));

        mockMvc.perform(get("/api/events")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + tokenFor(UserRole.USER)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].name", is("Future Event")));
    }

    @Test
    void searchEvents_byName_returnsMatchingEvents() throws Exception {
        clearBookingsAndEvents();
        eventRepository.saveAndFlush(new Event(
                "JAZZ-001", "Jazz Night", "Blue Hall", EventCategory.CONCERT,
                LocalDateTime.now().plusDays(1), new BigDecimal("40.00"), 50));
        eventRepository.saveAndFlush(new Event(
                "ROCK-001", "Rock Night", "Red Hall", EventCategory.CONCERT,
                LocalDateTime.now().plusDays(2), new BigDecimal("60.00"), 75));

        mockMvc.perform(get("/api/events/search")
                        .queryParam("name", "Jazz")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + tokenFor(UserRole.USER)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].name", is("Jazz Night")));
    }

    @Test
    void searchEvents_byVenue_returnsMatchingEvents() throws Exception {
        clearBookingsAndEvents();
        eventRepository.saveAndFlush(new Event(
                "JAZZ-002", "Jazz Night", "Blue Hall", EventCategory.CONCERT,
                LocalDateTime.now().plusDays(1), new BigDecimal("40.00"), 50));
        eventRepository.saveAndFlush(new Event(
                "ROCK-002", "Rock Night", "Red Hall", EventCategory.CONCERT,
                LocalDateTime.now().plusDays(2), new BigDecimal("60.00"), 75));

        mockMvc.perform(get("/api/events/search")
                        .queryParam("venue", "Blue Hall")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + tokenFor(UserRole.USER)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].name", is("Jazz Night")));
    }

    @Test
    void searchEvents_byCategoryDateAndPriceRange_returnsMatchingEvents() throws Exception {
        clearBookingsAndEvents();
        LocalDateTime now = LocalDateTime.now().withNano(0);
        LocalDateTime start = now.plusDays(2);
        LocalDateTime end = now.plusDays(8);
        eventRepository.saveAndFlush(new Event(
                "THEATRE-001", "In Range", "Main Hall", EventCategory.THEATRE,
                now.plusDays(5), new BigDecimal("75.00"), 50));
        eventRepository.saveAndFlush(new Event(
                "CONCERT-001", "Wrong Category", "Main Hall", EventCategory.CONCERT,
                now.plusDays(5), new BigDecimal("75.00"), 50));
        eventRepository.saveAndFlush(new Event(
                "THEATRE-002", "Too Early", "Main Hall", EventCategory.THEATRE,
                now.plusDays(1), new BigDecimal("75.00"), 50));
        eventRepository.saveAndFlush(new Event(
                "THEATRE-003", "Too Late", "Main Hall", EventCategory.THEATRE,
                now.plusDays(10), new BigDecimal("75.00"), 50));
        eventRepository.saveAndFlush(new Event(
                "THEATRE-004", "Too Cheap", "Main Hall", EventCategory.THEATRE,
                now.plusDays(5), new BigDecimal("25.00"), 50));
        eventRepository.saveAndFlush(new Event(
                "THEATRE-005", "Too Expensive", "Main Hall", EventCategory.THEATRE,
                now.plusDays(5), new BigDecimal("125.00"), 50));

        mockMvc.perform(get("/api/events/search")
                        .queryParam("category", "THEATRE")
                        .queryParam("startDateTime", start.toString())
                        .queryParam("endDateTime", end.toString())
                        .queryParam("minPrice", "50.00")
                        .queryParam("maxPrice", "100.00")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + tokenFor(UserRole.USER)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].name", is("In Range")));
    }

    private String tokenFor(UserRole role) {
        User user = new User("Test User", "test-" + role + "@example.com", "hashed-password", role);
        ReflectionTestUtils.setField(user, "id", UUID.randomUUID());
        return jwtService.generateToken(user);
    }

    private void clearBookingsAndEvents() {
        jdbcTemplate.update("DELETE FROM bookings");
        eventRepository.deleteAll();
    }
}