package com.incubyte.booking.repository;

import com.incubyte.booking.domain.Booking;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.UUID;

public interface BookingRepository extends JpaRepository<Booking, UUID> {

    List<Booking> findByUser_Id(UUID userId);

    // The affected-row count decides whether cancellation succeeded, not a prior read.
    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query(value = "UPDATE bookings SET status = 'CANCELLED' " +
            "WHERE id = :bookingId AND status = 'CONFIRMED'", nativeQuery = true)
    int markCancelled(@Param("bookingId") UUID bookingId);
}