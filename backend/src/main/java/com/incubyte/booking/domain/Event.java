package com.incubyte.booking.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "events", uniqueConstraints = @UniqueConstraint(name = "uk_events_event_code", columnNames = "event_code"))
public class Event {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(nullable = false, updatable = false)
    private UUID id;

    @NotBlank
    @Column(name = "event_code", nullable = false, length = 100)
    private String eventCode;

    @NotBlank
    @Column(nullable = false)
    private String name;

    @NotBlank
    @Column(nullable = false)
    private String venue;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 32)
    private EventCategory category;

    @NotNull
    @Future
    @Column(name = "date_time", nullable = false)
    private LocalDateTime dateTime;

    @NotNull
    @DecimalMin("0.00")
    @Digits(integer = 10, fraction = 2)
    @Column(name = "ticket_price", nullable = false, precision = 12, scale = 2)
    private BigDecimal ticketPrice;

    @PositiveOrZero
    @Column(name = "seats_available", nullable = false)
    private int seatsAvailable;

    @NotNull
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    protected Event() {
    }

    public Event(String eventCode, String name, String venue, EventCategory category, LocalDateTime dateTime,
                 BigDecimal ticketPrice, int seatsAvailable) {
        this.eventCode = eventCode;
        this.name = name;
        this.venue = venue;
        this.category = category;
        this.dateTime = dateTime;
        this.ticketPrice = ticketPrice;
        this.seatsAvailable = seatsAvailable;
    }

    @PrePersist
    protected void setCreatedAt() {
        if (createdAt == null) {
            createdAt = LocalDateTime.now();
        }
    }

    public UUID getId() {
        return id;
    }

    public String getEventCode() {
        return eventCode;
    }

    public String getName() {
        return name;
    }

    public String getVenue() {
        return venue;
    }

    public EventCategory getCategory() {
        return category;
    }

    public LocalDateTime getDateTime() {
        return dateTime;
    }

    public BigDecimal getTicketPrice() {
        return ticketPrice;
    }

    public int getSeatsAvailable() {
        return seatsAvailable;
    }

    public void update(String eventCode, String name, String venue, EventCategory category, LocalDateTime dateTime,
                       BigDecimal ticketPrice, int seatsAvailable) {
        this.eventCode = eventCode;
        this.name = name;
        this.venue = venue;
        this.category = category;
        this.dateTime = dateTime;
        this.ticketPrice = ticketPrice;
        this.seatsAvailable = seatsAvailable;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}