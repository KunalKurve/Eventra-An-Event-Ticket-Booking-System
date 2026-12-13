package com.incubyte.booking.repository;

import com.incubyte.booking.domain.Event;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public interface EventRepository extends JpaRepository<Event, UUID> {

    boolean existsByEventCode(String eventCode);

    List<Event> findByDateTimeAfter(LocalDateTime dateTime);

    List<Event> findByDateTimeAfterAndNameContainingIgnoreCase(LocalDateTime dateTime, String name);
}