import { useEffect, useState } from "react";
import api from "../api/client.js";

const categories = ["CONCERT", "CONFERENCE", "SPORTS", "THEATRE"];

function displayPrice(price) {
  return `$${Number(price).toFixed(2)}`;
}

function displayDate(dateTime) {
  return new Date(dateTime).toLocaleString();
}

export default function EventsPage() {
  const [events, setEvents] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");
  const [notice, setNotice] = useState("");
  const [searchParams, setSearchParams] = useState(null);
  const [name, setName] = useState("");
  const [venue, setVenue] = useState("");
  const [category, setCategory] = useState("");
  const [startDateTime, setStartDateTime] = useState("");
  const [endDateTime, setEndDateTime] = useState("");
  const [minPrice, setMinPrice] = useState("");
  const [maxPrice, setMaxPrice] = useState("");
  const [selectedEvent, setSelectedEvent] = useState(null);
  const [tickets, setTickets] = useState("1");
  const [bookingLoading, setBookingLoading] = useState(false);
  const [bookingError, setBookingError] = useState("");

  async function loadEvents(params) {
    setLoading(true);
    setError("");

    try {
      const response = params
        ? await api.get("/events/search", { params })
        : await api.get("/events");
      setEvents(response.data);
    } catch (requestError) {
      setError(
        requestError.response?.data?.message || "Unable to load events. Please try again.",
      );
    } finally {
      setLoading(false);
    }
  }

  useEffect(() => {
    loadEvents(null);
  }, []);

  function handleSearch(event) {
    event.preventDefault();
    const params = {};
    if (name.trim()) params.name = name.trim();
    if (venue.trim()) params.venue = venue.trim();
    if (category) params.category = category;
    if (startDateTime) params.startDateTime = startDateTime;
    if (endDateTime) params.endDateTime = endDateTime;
    if (minPrice) params.minPrice = minPrice;
    if (maxPrice) params.maxPrice = maxPrice;

    setSearchParams(params);
    setNotice("");
    loadEvents(params);
  }

  async function handleBooking(event) {
    event.preventDefault();
    setBookingLoading(true);
    setBookingError("");

    try {
      await api.post(`/events/${selectedEvent.id}/book`, { tickets: Number(tickets) });
      setSelectedEvent(null);
      setNotice("Booking confirmed.");
      await loadEvents(searchParams);
    } catch (requestError) {
      setBookingError(
        requestError.response?.data?.message || "Unable to book these tickets. Please try again.",
      );
    } finally {
      setBookingLoading(false);
    }
  }

  return (
    <main className="mx-auto max-w-7xl px-4 py-8 sm:px-6 lg:px-8">
      <section className="rounded-2xl bg-white p-6 shadow-sm">
        <div>
          <p className="text-sm font-semibold uppercase tracking-wide text-indigo-600">Discover</p>
          <h1 className="mt-2 text-3xl font-bold text-slate-900">Upcoming events</h1>
          <p className="mt-2 text-slate-600">Find an event and reserve your seats.</p>
        </div>

        <form className="mt-6 grid gap-4 sm:grid-cols-2 lg:grid-cols-4" onSubmit={handleSearch}>
          <label className="text-sm font-medium text-slate-700">
            Event name
            <input
              className="mt-1 w-full rounded-lg border border-slate-300 px-3 py-2"
              onChange={(event) => setName(event.target.value)}
              value={name}
            />
          </label>
          <label className="text-sm font-medium text-slate-700">
            Venue
            <input
              className="mt-1 w-full rounded-lg border border-slate-300 px-3 py-2"
              onChange={(event) => setVenue(event.target.value)}
              value={venue}
            />
          </label>
          <label className="text-sm font-medium text-slate-700">
            Category
            <select
              className="mt-1 w-full rounded-lg border border-slate-300 bg-white px-3 py-2"
              onChange={(event) => setCategory(event.target.value)}
              value={category}
            >
              <option value="">All categories</option>
              {categories.map((option) => (
                <option key={option} value={option}>
                  {option.charAt(0) + option.slice(1).toLowerCase()}
                </option>
              ))}
            </select>
          </label>
          <label className="text-sm font-medium text-slate-700">
            Starting after
            <input
              className="mt-1 w-full rounded-lg border border-slate-300 px-3 py-2"
              onChange={(event) => setStartDateTime(event.target.value)}
              type="datetime-local"
              value={startDateTime}
            />
          </label>
          <label className="text-sm font-medium text-slate-700">
            Ending before
            <input
              className="mt-1 w-full rounded-lg border border-slate-300 px-3 py-2"
              onChange={(event) => setEndDateTime(event.target.value)}
              type="datetime-local"
              value={endDateTime}
            />
          </label>
          <label className="text-sm font-medium text-slate-700">
            Minimum price
            <input
              className="mt-1 w-full rounded-lg border border-slate-300 px-3 py-2"
              min="0"
              onChange={(event) => setMinPrice(event.target.value)}
              step="0.01"
              type="number"
              value={minPrice}
            />
          </label>
          <label className="text-sm font-medium text-slate-700">
            Maximum price
            <input
              className="mt-1 w-full rounded-lg border border-slate-300 px-3 py-2"
              min="0"
              onChange={(event) => setMaxPrice(event.target.value)}
              step="0.01"
              type="number"
              value={maxPrice}
            />
          </label>
          <div className="flex items-end">
            <button
              className="w-full rounded-lg bg-indigo-600 px-4 py-2 font-semibold text-white hover:bg-indigo-700"
              type="submit"
            >
              Search events
            </button>
          </div>
        </form>
      </section>

      {notice && (
        <p className="mt-6 rounded-lg bg-emerald-50 px-4 py-3 text-emerald-800" role="status">
          {notice}
        </p>
      )}
      {error && (
        <p className="mt-6 rounded-lg bg-red-50 px-4 py-3 text-red-700" role="alert">
          {error}
        </p>
      )}

      <section className="mt-8" aria-label="Event results">
        {loading ? (
          <p className="rounded-xl bg-white p-8 text-center text-slate-600" role="status">
            Loading events...
          </p>
        ) : events.length === 0 ? (
          <p className="rounded-xl bg-white p-8 text-center text-slate-600">
            No events found. Try changing your filters.
          </p>
        ) : (
          <div className="grid gap-5 sm:grid-cols-2 lg:grid-cols-3">
            {events.map((event) => {
              const started = new Date(event.dateTime).getTime() <= Date.now();
              const soldOut = event.seatsAvailable <= 0;
              let buttonLabel = "Book tickets";
              if (soldOut) buttonLabel = "Sold out";
              else if (started) buttonLabel = "Event started";

              return (
                <article className="flex flex-col rounded-2xl bg-white p-6 shadow-sm" key={event.id}>
                  <div className="flex-1">
                    <span className="rounded-full bg-indigo-50 px-3 py-1 text-xs font-semibold text-indigo-700">
                      {event.category}
                    </span>
                    <h2 className="mt-4 text-xl font-bold text-slate-900">{event.name}</h2>
                    <p className="mt-2 text-slate-600">{event.venue}</p>
                    <p className="mt-1 text-sm text-slate-500">{displayDate(event.dateTime)}</p>
                    <p className="mt-4 font-semibold text-slate-900">{displayPrice(event.ticketPrice)}</p>
                    <p className="mt-1 text-sm text-slate-500">{event.seatsAvailable} seats available</p>
                  </div>
                  <button
                    aria-label={soldOut || started ? buttonLabel : `Book ${event.name}`}
                    className="mt-6 rounded-lg bg-slate-900 px-4 py-2 font-semibold text-white hover:bg-slate-700 disabled:cursor-not-allowed disabled:bg-slate-300"
                    disabled={soldOut || started}
                    onClick={() => {
                      setSelectedEvent(event);
                      setTickets("1");
                      setBookingError("");
                    }}
                    type="button"
                  >
                    {buttonLabel}
                  </button>
                </article>
              );
            })}
          </div>
        )}
      </section>

      {selectedEvent && (
        <div className="fixed inset-0 z-10 flex items-center justify-center bg-slate-950/50 p-4">
          <section
            aria-labelledby="booking-title"
            aria-modal="true"
            className="w-full max-w-md rounded-2xl bg-white p-6 shadow-xl"
            role="dialog"
          >
            <div className="flex items-start justify-between gap-4">
              <div>
                <h2 className="text-xl font-bold text-slate-900" id="booking-title">
                  Book {selectedEvent.name}
                </h2>
                <p className="mt-1 text-sm text-slate-600">{displayPrice(selectedEvent.ticketPrice)} per ticket</p>
              </div>
              <button
                aria-label="Close booking dialog"
                className="rounded px-2 py-1 text-slate-500 hover:bg-slate-100"
                onClick={() => setSelectedEvent(null)}
                type="button"
              >
                Close
              </button>
            </div>
            <form className="mt-6 space-y-4" onSubmit={handleBooking}>
              <label className="block text-sm font-medium text-slate-700" htmlFor="tickets">
                Tickets
              </label>
              <input
                className="w-full rounded-lg border border-slate-300 px-3 py-2"
                id="tickets"
                max={selectedEvent.seatsAvailable}
                min="1"
                onChange={(event) => setTickets(event.target.value)}
                required
                type="number"
                value={tickets}
              />
              {bookingError && (
                <p className="rounded-lg bg-red-50 px-3 py-2 text-sm text-red-700" role="alert">
                  {bookingError}
                </p>
              )}
              <button
                className="w-full rounded-lg bg-indigo-600 px-4 py-3 font-semibold text-white hover:bg-indigo-700 disabled:opacity-60"
                disabled={bookingLoading}
                type="submit"
              >
                {bookingLoading ? "Booking..." : "Confirm booking"}
              </button>
            </form>
          </section>
        </div>
      )}
    </main>
  );
}