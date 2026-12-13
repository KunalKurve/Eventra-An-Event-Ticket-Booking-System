import { afterEach, expect, test, vi } from "vitest";

afterEach(() => {
  vi.unstubAllEnvs();
  vi.resetModules();
});

test("uses the configured API host and backend prefix", async () => {
  vi.stubEnv("VITE_API_URL", "http://localhost:8080");

  const { default: api } = await import("./client.js");

  expect(api.defaults.baseURL).toBe("http://localhost:8080/api");
});