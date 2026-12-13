package com.incubyte.booking.service;

import com.incubyte.booking.domain.Event;
import com.incubyte.booking.domain.EventCategory;
import com.incubyte.booking.repository.EventRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Component
@Profile("demo & !test")
public class DevDataSeeder implements CommandLineRunner {

    private final EventRepository eventRepository;

    public DevDataSeeder(EventRepository eventRepository) {
        this.eventRepository = eventRepository;
    }

    @Override
    public void run(String... args) {
        List<Event> events = createDemoEvents();
        for (Event event : events) {
            if (!eventRepository.existsByEventCode(event.getEventCode())) {
                eventRepository.save(event);
            }
        }
    }

    private List<Event> createDemoEvents() {
        List<Event> events = new ArrayList<>();
        LocalDateTime today = LocalDateTime.now().withNano(0);

        events.add(new Event("DEMO-CONCERT-001", "Northern Lights", "Harbor Arena", EventCategory.CONCERT,
                today.plusDays(2).withHour(19), new BigDecimal("75.00"), 1200));
        events.add(new Event("DEMO-CONFERENCE-001", "Future of AI", "Downtown Convention Center",
                EventCategory.CONFERENCE, today.plusDays(4).withHour(9), new BigDecimal("299.99"), 450));
        events.add(new Event("DEMO-SPORTS-001", "City FC vs United", "Riverside Stadium", EventCategory.SPORTS,
                today.plusDays(6).withHour(18), new BigDecimal("44.50"), 20000));
        events.add(new Event("DEMO-THEATRE-001", "Hamlet", "Grand Theatre", EventCategory.THEATRE,
                today.plusDays(8).withHour(20), new BigDecimal("60.00"), 350));
        events.add(new Event("DEMO-CONCERT-002", "Jazz by the Bay", "Blue Note Club", EventCategory.CONCERT,
                today.plusDays(10).withHour(20), new BigDecimal("35.00"), 250));
        events.add(new Event("DEMO-CONFERENCE-002", "Cloud Summit", "Innovation Hub", EventCategory.CONFERENCE,
                today.plusDays(12).withHour(9), new BigDecimal("425.50"), 600));
        events.add(new Event("DEMO-SPORTS-002", "Championship Final", "National Arena", EventCategory.SPORTS,
                today.plusDays(14).withHour(17), new BigDecimal("125.00"), 30000));
        events.add(new Event("DEMO-THEATRE-002", "The Glass Menagerie", "Parkside Playhouse",
                EventCategory.THEATRE, today.plusDays(16).withHour(19), new BigDecimal("55.25"), 220));
        events.add(new Event("DEMO-CONCERT-003", "Summer Sound", "Harbor Arena", EventCategory.CONCERT,
                today.plusDays(18).withHour(18), new BigDecimal("99.99"), 3000));
        events.add(new Event("DEMO-CONFERENCE-003", "Design Systems Live", "Innovation Hub",
                EventCategory.CONFERENCE, today.plusDays(20).withHour(10), new BigDecimal("175.00"), 300));
        events.add(new Event("DEMO-SPORTS-003", "Tennis Open", "City Tennis Center", EventCategory.SPORTS,
                today.plusDays(22).withHour(11), new BigDecimal("88.00"), 5000));
        events.add(new Event("DEMO-THEATRE-003", "A Midsummer Night's Dream", "Grand Theatre",
                EventCategory.THEATRE, today.plusDays(24).withHour(19), new BigDecimal("45.00"), 300));

        return events;
    }
}