import { fireEvent, render, screen, waitFor } from "@testing-library/react";
import { beforeEach, describe, expect, it, vi } from "vitest";
import api from "../api/client.js";
import BookingsPage from "./BookingsPage.jsx";

vi.mock("../api/client.js", () => ({
  default: {
    get: vi.fn(),
    post: vi.fn(),
  },
}));

describe("BookingsPage", () => {
  const booking = {
    id: "booking-123",
    eventId: "event-456",
    tickets: 2,
    totalPrice: 100,
    bookedAt: "2026-12-10T12:00:00",
    status: "CONFIRMED",
  };

  beforeEach(() => {
    vi.clearAllMocks();
    api.get.mockResolvedValue({ data: [booking] });
    api.post.mockResolvedValue({ data: { ...booking, status: "CANCELLED" } });
  });

  it("bookings_currentUserCancelsConfirmedBooking_updatesStatus", async () => {
    render(<BookingsPage />);

    expect(await screen.findByText("Event event-456")).toBeTruthy();
    expect(api.get).toHaveBeenCalledWith("/bookings/me");
    expect(screen.getByText("2 tickets")).toBeTruthy();
    expect(screen.getByText("CONFIRMED")).toBeTruthy();

    fireEvent.click(screen.getByRole("button", { name: "Cancel booking" }));

    await waitFor(() => {
      expect(api.post).toHaveBeenCalledWith("/bookings/booking-123/cancel");
    });
    expect(await screen.findByText("CANCELLED")).toBeTruthy();
  });
});