CREATE TABLE bookings (
    id UUID PRIMARY KEY,
    user_id UUID NOT NULL REFERENCES users(id),
    event_id UUID NOT NULL REFERENCES events(id),
    tickets INTEGER NOT NULL CHECK (tickets >= 1),
    total_price NUMERIC(12, 2) NOT NULL CHECK (total_price >= 0),
    booked_at TIMESTAMP WITHOUT TIME ZONE NOT NULL,
    status VARCHAR(16) NOT NULL CHECK (status IN ('CONFIRMED', 'CANCELLED'))
);