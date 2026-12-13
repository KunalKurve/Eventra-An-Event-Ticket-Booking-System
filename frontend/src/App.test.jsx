import { render, screen } from "@testing-library/react";
import { afterEach, expect, test } from "vitest";
import App from "./App.jsx";
import { AuthProvider } from "./auth/AuthContext.jsx";

afterEach(() => {
  localStorage.clear();
  window.history.replaceState({}, "", "/");
});

test("nonAdminUser_hidesAdminLinkAndGetsNotAuthorizedPage", () => {
  const payload = btoa(JSON.stringify({ role: "USER" }));
  localStorage.setItem("booking-token", `header.${payload}.signature`);
  window.history.pushState({}, "", "/admin");

  render(
    <AuthProvider>
      <App />
    </AuthProvider>,
  );

  expect(screen.queryByRole("link", { name: "Admin" })).toBeNull();
  expect(screen.getByRole("heading", { name: "Not authorized" })).toBeTruthy();
});