import { useEffect, useState } from "react";
import api from "../api/client.js";

const emptyEventForm = {
  eventCode: "",
  name: "",
  venue: "",
  category: "CONCERT",
  dateTime: "",
  ticketPrice: "",
  seatsAvailable: "0",
};

function displayDate(dateTime) {
  return new Date(dateTime).toLocaleString();
}

export default function AdminEventsPage() {
  const [events, setEvents] = useState([]);
  const [form, setForm] = useState({ ...emptyEventForm });
  const [editingId, setEditingId] = useState("");
  const [seats, setSeats] = useState("");
  const [loading, setLoading] = useState(true);
  const [saving, setSaving] = useState(false);
  const [actionId, setActionId] = useState("");
  const [error, setError] = useState("");
  const [notice, setNotice] = useState("");

  async function loadEvents() {
    setLoading(true);
    setError("");

    try {
      const response = await api.get("/events");
      setEvents(response.data);
    } catch (requestError) {
      setError(requestError.response?.data?.message || "Unable to load events. Please try again.");
    } finally {
      setLoading(false);
    }
  }

  useEffect(() => {
    loadEvents();
  }, []);

  function handleFieldChange(event) {
    const field = event.target.name;
    const value = event.target.value;
    setForm({ ...form, [field]: value });
  }

  function buildRequest() {
    return {
      eventCode: form.eventCode,
      name: form.name,
      venue: form.venue,
      category: form.category,
      dateTime: form.dateTime,
      ticketPrice: Number(form.ticketPrice),
      seatsAvailable: Number(form.seatsAvailable),
    };
  }

  function replaceEvent(updatedEvent) {
    const updatedEvents = [];
    for (const event of events) {
      if (event.id === updatedEvent.id) {
        updatedEvents.push(updatedEvent);
      } else {
        updatedEvents.push(event);
      }
    }
    setEvents(updatedEvents);
  }

  async function handleSave(event) {
    event.preventDefault();
    setSaving(true);
    setError("");
    setNotice("");
    const request = buildRequest();

    try {
      if (editingId) {
        const response = await api.put(`/events/${editingId}`, request);
        replaceEvent(response.data);
        setNotice("Event updated.");
        setEditingId("");
      } else {
        const response = await api.post("/events", request);
        setEvents([...events, response.data]);
        setNotice("Event created.");
      }
      setForm({ ...emptyEventForm });
    } catch (requestError) {
      setError(requestError.response?.data?.message || "Unable to save the event. Please try again.");
    } finally {
      setSaving(false);
    }
  }

  function startEditing(event) {
    setEditingId(event.id);
    setForm({
      eventCode: event.eventCode,
      name: event.name,
      venue: event.venue,
      category: event.category,
      dateTime: event.dateTime.slice(0, 16),
      ticketPrice: String(event.ticketPrice),
      seatsAvailable: String(event.seatsAvailable),
    });
    setError("");
    setNotice("");
  }

  function stopEditing() {
    setEditingId("");
    setForm({ ...emptyEventForm });
  }

  async function handleDelete(event) {
    setActionId(event.id);
    setError("");
    setNotice("");

    try {
      await api.delete(`/events/${event.id}`);
      const remainingEvents = [];
      for (const currentEvent of events) {
        if (currentEvent.id !== event.id) {
          remainingEvents.push(currentEvent);
        }
      }
      setEvents(remainingEvents);
      if (editingId === event.id) stopEditing();
      setNotice("Event deleted.");
    } catch (requestError) {
      setError(requestError.response?.data?.message || "Unable to delete the event. Please try again.");
    } finally {
      setActionId("");
    }
  }

  async function handleAddSeats(event) {
    event.preventDefault();
    setActionId(event.currentTarget.dataset.eventId);
    setError("");
    setNotice("");

    try {
      const response = await api.post(`/events/${event.currentTarget.dataset.eventId}/add-seats`, {
        seats: Number(seats),
      });
      replaceEvent(response.data);
      setSeats("");
      setNotice("Seats added.");
    } catch (requestError) {
      setError(requestError.response?.data?.message || "Unable to add seats. Please try again.");
    } finally {
      setActionId("");
    }
  }

  return (
    <main className="mx-auto max-w-7xl px-4 py-8 sm:px-6 lg:px-8">
      <div>
        <p className="text-sm font-semibold uppercase tracking-wide text-indigo-600">Administration</p>
        <h1 className="mt-2 text-3xl font-bold text-slate-900">Manage events</h1>
        <p className="mt-2 text-slate-600">Create events, update details, and manage available seats.</p>
      </div>

      {error && (
        <p className="mt-6 rounded-lg bg-red-50 px-4 py-3 text-red-700" role="alert">
          {error}
        </p>
      )}
      {notice && (
        <p className="mt-6 rounded-lg bg-emerald-50 px-4 py-3 text-emerald-800" role="status">
          {notice}
        </p>
      )}

      <section className="mt-8 rounded-2xl bg-white p-6 shadow-sm">
        <h2 className="text-xl font-bold text-slate-900">
          {editingId ? "Edit event" : "Create event"}
        </h2>
        <form className="mt-5 grid gap-4 sm:grid-cols-2 lg:grid-cols-4" onSubmit={handleSave}>
          <label className="text-sm font-medium text-slate-700">
            Event code
            <input
              className="mt-1 w-full rounded-lg border border-slate-300 px-3 py-2"
              name="eventCode"
              onChange={handleFieldChange}
              required
              value={form.eventCode}
            />
          </label>
          <label className="text-sm font-medium text-slate-700">
            Event name
            <input
              className="mt-1 w-full rounded-lg border border-slate-300 px-3 py-2"
              name="name"
              onChange={handleFieldChange}
              required
              value={form.name}
            />
          </label>
          <label className="text-sm font-medium text-slate-700">
            Venue
            <input
              className="mt-1 w-full rounded-lg border border-slate-300 px-3 py-2"
              name="venue"
              onChange={handleFieldChange}
              required
              value={form.venue}
            />
          </label>
          <label className="text-sm font-medium text-slate-700">
            Category
            <select
              className="mt-1 w-full rounded-lg border border-slate-300 bg-white px-3 py-2"
              name="category"
              onChange={handleFieldChange}
              value={form.category}
            >
              <option value="CONCERT">Concert</option>
              <option value="CONFERENCE">Conference</option>
              <option value="SPORTS">Sports</option>
              <option value="THEATRE">Theatre</option>
            </select>
          </label>
          <label className="text-sm font-medium text-slate-700">
            Date and time
            <input
              className="mt-1 w-full rounded-lg border border-slate-300 px-3 py-2"
              name="dateTime"
              onChange={handleFieldChange}
              required
              type="datetime-local"
              value={form.dateTime}
            />
          </label>
          <label className="text-sm font-medium text-slate-700">
            Ticket price
            <input
              className="mt-1 w-full rounded-lg border border-slate-300 px-3 py-2"
              min="0"
              name="ticketPrice"
              onChange={handleFieldChange}
              required
              step="0.01"
              type="number"
              value={form.ticketPrice}
            />
          </label>
          <label className="text-sm font-medium text-slate-700">
            Seats available
            <input
              className="mt-1 w-full rounded-lg border border-slate-300 px-3 py-2"
              min="0"
              name="seatsAvailable"
              onChange={handleFieldChange}
              required
              step="1"
              type="number"
              value={form.seatsAvailable}
            />
          </label>
          <div className="flex items-end gap-3">
            <button
              className="rounded-lg bg-indigo-600 px-4 py-2 font-semibold text-white hover:bg-indigo-700 disabled:opacity-60"
              disabled={saving}
              type="submit"
            >
              {saving ? "Saving..." : editingId ? "Save changes" : "Create event"}
            </button>
            {editingId && (
              <button
                className="rounded-lg border border-slate-300 px-4 py-2 font-semibold text-slate-700"
                onClick={stopEditing}
                type="button"
              >
                Cancel edit
              </button>
            )}
          </div>
        </form>
      </section>

      <section className="mt-8" aria-label="Manage existing events">
        <h2 className="text-xl font-bold text-slate-900">Existing events</h2>
        {loading ? (
          <p className="mt-4 rounded-xl bg-white p-8 text-center text-slate-600" role="status">
            Loading events...
          </p>
        ) : events.length === 0 ? (
          <p className="mt-4 rounded-xl bg-white p-8 text-center text-slate-600">
            No events to manage yet.
          </p>
        ) : (
          <div className="mt-4 grid gap-5 lg:grid-cols-2">
            {events.map((event) => (
              <article className="rounded-2xl bg-white p-6 shadow-sm" key={event.id}>
                <div className="flex flex-wrap items-start justify-between gap-4">
                  <div>
                    <p className="text-xs font-semibold uppercase tracking-wide text-indigo-600">
                      {event.eventCode} · {event.category}
                    </p>
                    <h3 className="mt-2 text-xl font-bold text-slate-900">{event.name}</h3>
                    <p className="mt-1 text-slate-600">{event.venue}</p>
                    <p className="mt-1 text-sm text-slate-500">{displayDate(event.dateTime)}</p>
                    <p className="mt-2 text-sm text-slate-600">
                      {event.seatsAvailable} seats · ${Number(event.ticketPrice).toFixed(2)} per ticket
                    </p>
                  </div>
                  <div className="flex gap-2">
                    <button
                      className="rounded-lg border border-slate-300 px-3 py-2 text-sm font-semibold text-slate-700 hover:bg-slate-50"
                      onClick={() => startEditing(event)}
                      type="button"
                    >
                      Edit {event.name}
                    </button>
                    <button
                      className="rounded-lg border border-red-300 px-3 py-2 text-sm font-semibold text-red-700 hover:bg-red-50 disabled:opacity-60"
                      disabled={actionId === event.id}
                      onClick={() => handleDelete(event)}
                      type="button"
                    >
                      Delete {event.name}
                    </button>
                  </div>
                </div>
                <form
                  className="mt-5 flex flex-wrap items-end gap-3 border-t border-slate-100 pt-4"
                  data-event-id={event.id}
                  onSubmit={handleAddSeats}
                >
                  <label className="text-sm font-medium text-slate-700">
                    Seats to add to {event.name}
                    <input
                      className="mt-1 block w-40 rounded-lg border border-slate-300 px-3 py-2"
                      min="1"
                      onChange={(changeEvent) => setSeats(changeEvent.target.value)}
                      required
                      step="1"
                      type="number"
                      value={seats}
                    />
                  </label>
                  <button
                    className="rounded-lg bg-slate-900 px-4 py-2 text-sm font-semibold text-white hover:bg-slate-700 disabled:opacity-60"
                    disabled={actionId === event.id}
                    type="submit"
                  >
                    Add seats to {event.name}
                  </button>
                </form>
              </article>
            ))}
          </div>
        )}
      </section>
    </main>
  );
}