package com.incubyte.booking.repository;

import com.incubyte.booking.domain.Event;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface EventRepository extends JpaRepository<Event, UUID> {

    boolean existsByEventCode(String eventCode);
}