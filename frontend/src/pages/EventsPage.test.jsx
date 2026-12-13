import { fireEvent, render, screen, waitFor } from "@testing-library/react";
import { beforeEach, describe, expect, it, vi } from "vitest";
import api from "../api/client.js";
import EventsPage from "./EventsPage.jsx";

vi.mock("../api/client.js", () => ({
  default: {
    get: vi.fn(),
    post: vi.fn(),
  },
}));

describe("EventsPage", () => {
  beforeEach(() => {
    vi.clearAllMocks();
    api.get.mockResolvedValue({
      data: [
        {
          id: "available-event",
          name: "Indie Night",
          venue: "City Hall",
          category: "CONCERT",
          dateTime: new Date(Date.now() + 86400000).toISOString(),
          ticketPrice: 50,
          seatsAvailable: 4,
        },
        {
          id: "sold-out-event",
          name: "Sold Out Show",
          venue: "City Hall",
          category: "CONCERT",
          dateTime: new Date(Date.now() + 86400000).toISOString(),
          ticketPrice: 60,
          seatsAvailable: 0,
        },
        {
          id: "started-event",
          name: "Started Show",
          venue: "City Hall",
          category: "CONCERT",
          dateTime: new Date(Date.now() - 60000).toISOString(),
          ticketPrice: 70,
          seatsAvailable: 4,
        },
      ],
    });
    api.post.mockResolvedValue({ data: { status: "CONFIRMED" } });
  });

  it("events_filtersAndBooksAvailableEvent_disablesUnavailableEvents", async () => {
    render(<EventsPage />);

    expect(await screen.findByText("Indie Night")).toBeTruthy();
    expect(api.get).toHaveBeenCalledWith("/events");
    expect(screen.getByRole("button", { name: "Sold out" }).disabled).toBe(true);
    expect(screen.getByRole("button", { name: "Event started" }).disabled).toBe(true);

    fireEvent.change(screen.getByLabelText("Event name"), {
      target: { value: "Indie" },
    });
    fireEvent.change(screen.getByLabelText("Category"), {
      target: { value: "CONCERT" },
    });
    fireEvent.click(screen.getByRole("button", { name: "Search events" }));

    await waitFor(() => {
      expect(api.get).toHaveBeenLastCalledWith("/events/search", {
        params: { name: "Indie", category: "CONCERT" },
      });
    });

    fireEvent.click(screen.getByRole("button", { name: "Book Indie Night" }));
    fireEvent.change(screen.getByLabelText("Tickets"), {
      target: { value: "2" },
    });
    fireEvent.click(screen.getByRole("button", { name: "Confirm booking" }));

    await waitFor(() => {
      expect(api.post).toHaveBeenCalledWith("/events/available-event/book", {
        tickets: 2,
      });
    });
    expect(await screen.findByText("Booking confirmed.")).toBeTruthy();
  });
});