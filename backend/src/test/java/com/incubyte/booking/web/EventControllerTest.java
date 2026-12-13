package com.incubyte.booking.web;

import com.incubyte.booking.BookingApplication;
import com.incubyte.booking.domain.User;
import com.incubyte.booking.domain.UserRole;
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

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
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

    private String tokenFor(UserRole role) {
        User user = new User("Test User", "test-" + role + "@example.com", "hashed-password", role);
        ReflectionTestUtils.setField(user, "id", UUID.randomUUID());
        return jwtService.generateToken(user);
    }
}