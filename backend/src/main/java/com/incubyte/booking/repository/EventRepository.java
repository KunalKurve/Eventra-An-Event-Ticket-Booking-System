package com.incubyte.booking.repository;

import com.incubyte.booking.domain.Event;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public interface EventRepository extends JpaRepository<Event, UUID> {

    boolean existsByEventCode(String eventCode);

    List<Event> findByDateTimeAfter(LocalDateTime dateTime);

    @Query("""
            SELECT event FROM Event event
            WHERE event.dateTime > :dateTime
              AND (:name IS NULL OR LOWER(event.name) LIKE LOWER(CONCAT('%', :name, '%')))
              AND (:venue IS NULL OR LOWER(event.venue) LIKE LOWER(CONCAT('%', :venue, '%')))
            """)
    List<Event> searchUpcomingByNameAndVenue(
            @Param("dateTime") LocalDateTime dateTime,
            @Param("name") String name,
            @Param("venue") String venue);
}