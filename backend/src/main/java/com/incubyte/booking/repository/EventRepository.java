package com.incubyte.booking.repository;

import com.incubyte.booking.domain.Event;
import com.incubyte.booking.domain.EventCategory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public interface EventRepository extends JpaRepository<Event, UUID> {

    boolean existsByEventCode(String eventCode);

    boolean existsByEventCodeAndIdNot(String eventCode, UUID id);

    List<Event> findByDateTimeAfter(LocalDateTime dateTime);

    // The affected-row count decides whether seats were reserved, not a prior read.
    @Modifying
    @Query("UPDATE Event event SET event.seatsAvailable = event.seatsAvailable - :tickets " +
            "WHERE event.id = :eventId AND event.seatsAvailable >= :tickets")
    int reserveSeats(@Param("eventId") UUID eventId, @Param("tickets") int tickets);

    // The affected-row count decides whether seats were restored, not a prior read.
    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("UPDATE Event event SET event.seatsAvailable = event.seatsAvailable + :tickets " +
            "WHERE event.id = :eventId")
    int addSeats(@Param("eventId") UUID eventId, @Param("tickets") int tickets);

    @Query("""
            SELECT event FROM Event event
            WHERE event.dateTime > :dateTime
              AND (:name IS NULL OR LOWER(event.name) LIKE LOWER(CONCAT('%', :name, '%')))
              AND (:venue IS NULL OR LOWER(event.venue) LIKE LOWER(CONCAT('%', :venue, '%')))
              AND (:category IS NULL OR event.category = :category)
              AND (:startDateTime IS NULL OR event.dateTime >= :startDateTime)
              AND (:endDateTime IS NULL OR event.dateTime <= :endDateTime)
              AND (:minPrice IS NULL OR event.ticketPrice >= :minPrice)
              AND (:maxPrice IS NULL OR event.ticketPrice <= :maxPrice)
            """)
    List<Event> searchUpcomingByNameAndVenue(
            @Param("dateTime") LocalDateTime dateTime,
            @Param("name") String name,
            @Param("venue") String venue,
            @Param("category") EventCategory category,
            @Param("startDateTime") LocalDateTime startDateTime,
            @Param("endDateTime") LocalDateTime endDateTime,
            @Param("minPrice") BigDecimal minPrice,
            @Param("maxPrice") BigDecimal maxPrice);
}