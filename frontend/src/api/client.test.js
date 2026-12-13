import { afterEach, expect, test, vi } from "vitest";

afterEach(() => {
  vi.unstubAllEnvs();
  vi.resetModules();
});

test("uses the configured full API base URL without appending a path", async () => {
  vi.stubEnv("VITE_API_BASE_URL", "https://eventra-an-event-ticket-booking-system.onrender.com/api");

  const { default: api } = await import("./client.js");

  expect(api.defaults.baseURL).toBe("https://eventra-an-event-ticket-booking-system.onrender.com/api");
});