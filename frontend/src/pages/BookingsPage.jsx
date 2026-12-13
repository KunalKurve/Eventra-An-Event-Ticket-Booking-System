import { useEffect, useState } from "react";
import api from "../api/client.js";

function displayPrice(price) {
  return `$${Number(price).toFixed(2)}`;
}

function displayDate(dateTime) {
  return new Date(dateTime).toLocaleString();
}

export default function BookingsPage() {
  const [bookings, setBookings] = useState([]);
  const [loading, setLoading] = useState(true);
  const [cancelingId, setCancelingId] = useState("");
  const [error, setError] = useState("");

  async function loadBookings() {
    setLoading(true);
    setError("");

    try {
      const response = await api.get("/bookings/me");
      setBookings(response.data);
    } catch (requestError) {
      setError(
        requestError.response?.data?.message || "Unable to load your bookings. Please try again.",
      );
    } finally {
      setLoading(false);
    }
  }

  useEffect(() => {
    loadBookings();
  }, []);

  async function handleCancel(booking) {
    setCancelingId(booking.id);
    setError("");

    try {
      const response = await api.post(`/bookings/${booking.id}/cancel`);
      setBookings((currentBookings) => {
        const updatedBookings = [];
        for (const currentBooking of currentBookings) {
          if (currentBooking.id === booking.id) {
            updatedBookings.push(response.data);
          } else {
            updatedBookings.push(currentBooking);
          }
        }
        return updatedBookings;
      });
    } catch (requestError) {
      setError(
        requestError.response?.data?.message || "Unable to cancel this booking. Please try again.",
      );
    } finally {
      setCancelingId("");
    }
  }

  return (
    <main className="mx-auto max-w-5xl px-4 py-8 sm:px-6 lg:px-8">
      <div>
        <p className="text-sm font-semibold uppercase tracking-wide text-indigo-600">Your tickets</p>
        <h1 className="mt-2 text-3xl font-bold text-slate-900">My Bookings</h1>
        <p className="mt-2 text-slate-600">Review or cancel your confirmed bookings.</p>
      </div>

      {error && (
        <p className="mt-6 rounded-lg bg-red-50 px-4 py-3 text-red-700" role="alert">
          {error}
        </p>
      )}

      <section className="mt-8" aria-label="Your bookings">
        {loading ? (
          <p className="rounded-xl bg-white p-8 text-center text-slate-600" role="status">
            Loading bookings...
          </p>
        ) : bookings.length === 0 ? (
          <p className="rounded-xl bg-white p-8 text-center text-slate-600">
            You do not have any bookings yet.
          </p>
        ) : (
          <div className="space-y-4">
            {bookings.map((booking) => (
              <article
                className="flex flex-col gap-5 rounded-2xl bg-white p-6 shadow-sm sm:flex-row sm:items-center sm:justify-between"
                key={booking.id}
              >
                <div>
                  <p className="text-sm font-medium text-slate-500">Event {booking.eventId}</p>
                  <p className="mt-2 font-semibold text-slate-900">{booking.tickets} tickets</p>
                  <p className="mt-1 text-sm text-slate-600">Total: {displayPrice(booking.totalPrice)}</p>
                  <p className="mt-1 text-sm text-slate-500">Booked {displayDate(booking.bookedAt)}</p>
                </div>
                <div className="flex items-center gap-4">
                  <span
                    className={
                      booking.status === "CONFIRMED"
                        ? "rounded-full bg-emerald-50 px-3 py-1 text-sm font-semibold text-emerald-700"
                        : "rounded-full bg-slate-100 px-3 py-1 text-sm font-semibold text-slate-600"
                    }
                  >
                    {booking.status}
                  </span>
                  {booking.status === "CONFIRMED" && (
                    <button
                      className="rounded-lg border border-red-300 px-4 py-2 text-sm font-semibold text-red-700 hover:bg-red-50 disabled:cursor-not-allowed disabled:opacity-60"
                      disabled={cancelingId === booking.id}
                      onClick={() => handleCancel(booking)}
                      type="button"
                    >
                      {cancelingId === booking.id ? "Cancelling..." : "Cancel booking"}
                    </button>
                  )}
                </div>
              </article>
            ))}
          </div>
        )}
      </section>
    </main>
  );
}