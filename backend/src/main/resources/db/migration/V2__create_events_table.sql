CREATE TABLE events (
    id UUID PRIMARY KEY,
    event_code VARCHAR(100) NOT NULL,
    name VARCHAR(255) NOT NULL,
    venue VARCHAR(255) NOT NULL,
    category VARCHAR(32) NOT NULL CHECK (category IN ('CONCERT', 'CONFERENCE', 'SPORTS', 'THEATRE')),
    date_time TIMESTAMP WITHOUT TIME ZONE NOT NULL,
    ticket_price NUMERIC(12, 2) NOT NULL CHECK (ticket_price >= 0),
    seats_available INTEGER NOT NULL CHECK (seats_available >= 0),
    created_at TIMESTAMP WITHOUT TIME ZONE NOT NULL,
    CONSTRAINT uk_events_event_code UNIQUE (event_code)
);