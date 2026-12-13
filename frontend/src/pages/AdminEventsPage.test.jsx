import { fireEvent, render, screen, waitFor } from "@testing-library/react";
import { beforeEach, describe, expect, it, vi } from "vitest";
import api from "../api/client.js";
import AdminEventsPage from "./AdminEventsPage.jsx";

vi.mock("../api/client.js", () => ({
  default: {
    delete: vi.fn(),
    get: vi.fn(),
    post: vi.fn(),
    put: vi.fn(),
  },
}));

describe("AdminEventsPage", () => {
  const eventDateTime = new Date(Date.now() + 86400000).toISOString().slice(0, 16);
  const event = {
    id: "event-1",
    eventCode: "JAZZ-1",
    name: "Jazz Night",
    venue: "City Hall",
    category: "CONCERT",
    dateTime: eventDateTime,
    ticketPrice: 50,
    seatsAvailable: 10,
  };
  const updatedEvent = { ...event, name: "Updated Jazz Night", seatsAvailable: 13 };

  beforeEach(() => {
    vi.clearAllMocks();
    api.get.mockResolvedValue({ data: [event] });
    api.post
      .mockResolvedValueOnce({
        data: {
          ...event,
          id: "event-2",
          eventCode: "NEW-1",
          name: "New Show",
          venue: "Arena",
          ticketPrice: 75,
          seatsAvailable: 8,
        },
      })
      .mockResolvedValueOnce({ data: updatedEvent });
    api.put.mockResolvedValue({ data: updatedEvent });
    api.delete.mockResolvedValue({ data: null });
  });

  it("admin_managesEvents_createsUpdatesDeletesAndAddsSeats", async () => {
    render(<AdminEventsPage />);

    expect(await screen.findByText("Jazz Night")).toBeTruthy();
    expect(api.get).toHaveBeenCalledWith("/events");

    fireEvent.change(screen.getByLabelText("Event code"), {
      target: { value: "NEW-1" },
    });
    fireEvent.change(screen.getByLabelText("Event name"), {
      target: { value: "New Show" },
    });
    fireEvent.change(screen.getByLabelText("Venue"), {
      target: { value: "Arena" },
    });
    fireEvent.change(screen.getByLabelText("Category"), {
      target: { value: "CONCERT" },
    });
    fireEvent.change(screen.getByLabelText("Date and time"), {
      target: { value: eventDateTime },
    });
    fireEvent.change(screen.getByLabelText("Ticket price"), {
      target: { value: "75" },
    });
    fireEvent.change(screen.getByLabelText("Seats available"), {
      target: { value: "8" },
    });
    fireEvent.click(screen.getByRole("button", { name: "Create event" }));

    await waitFor(() => {
      expect(api.post).toHaveBeenCalledWith("/events", {
        eventCode: "NEW-1",
        name: "New Show",
        venue: "Arena",
        category: "CONCERT",
        dateTime: eventDateTime,
        ticketPrice: 75,
        seatsAvailable: 8,
      });
    });

    fireEvent.click(screen.getByRole("button", { name: "Edit Jazz Night" }));
    fireEvent.change(screen.getByLabelText("Event name"), {
      target: { value: "Updated Jazz Night" },
    });
    fireEvent.click(screen.getByRole("button", { name: "Save changes" }));

    await waitFor(() => {
      expect(api.put).toHaveBeenCalledWith(`/events/${event.id}`, {
        eventCode: event.eventCode,
        name: "Updated Jazz Night",
        venue: event.venue,
        category: event.category,
        dateTime: eventDateTime,
        ticketPrice: 50,
        seatsAvailable: 10,
      });
    });

    fireEvent.change(screen.getByLabelText("Seats to add to Updated Jazz Night"), {
      target: { value: "3" },
    });
    fireEvent.click(screen.getByRole("button", { name: "Add seats to Updated Jazz Night" }));

    await waitFor(() => {
      expect(api.post).toHaveBeenLastCalledWith(`/events/${event.id}/add-seats`, { seats: 3 });
    });

    fireEvent.click(screen.getByRole("button", { name: "Delete Updated Jazz Night" }));
    await waitFor(() => {
      expect(api.delete).toHaveBeenCalledWith(`/events/${event.id}`);
    });
    expect(screen.queryByText("Updated Jazz Night")).toBeNull();
  });
});