package com.incubyte.booking.service;

import com.incubyte.booking.domain.Event;
import com.incubyte.booking.domain.EventCategory;
import com.incubyte.booking.repository.EventRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.annotation.Profile;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class DevDataSeederTest {

    @Mock
    private EventRepository eventRepository;

    @Test
    void run_demoProfile_seedsTwelveVariedEventsAndExcludesTests() {
        DevDataSeeder seeder = new DevDataSeeder(eventRepository);

        seeder.run();

        ArgumentCaptor<Event> eventCaptor = ArgumentCaptor.forClass(Event.class);
        verify(eventRepository, times(12)).save(eventCaptor.capture());
        List<Event> events = eventCaptor.getAllValues();

        Set<EventCategory> categories = new HashSet<>();
        Set<String> venues = new HashSet<>();
        Set<String> dates = new HashSet<>();
        Set<String> prices = new HashSet<>();
        for (Event event : events) {
            categories.add(event.getCategory());
            venues.add(event.getVenue());
            dates.add(event.getDateTime().toString());
            prices.add(event.getTicketPrice().toPlainString());
        }

        assertEquals(4, categories.size());
        assertTrue(venues.size() > 1);
        assertEquals(12, dates.size());
        assertTrue(prices.size() > 1);

        Profile profile = DevDataSeeder.class.getAnnotation(Profile.class);
        assertNotNull(profile);
        assertEquals("demo & !test", profile.value()[0]);
    }
}