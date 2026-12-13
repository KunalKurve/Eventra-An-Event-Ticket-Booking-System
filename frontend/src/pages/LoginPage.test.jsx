import { fireEvent, render, screen, waitFor } from "@testing-library/react";
import { beforeEach, describe, expect, it, vi } from "vitest";
import { MemoryRouter, Route, Routes } from "react-router-dom";
import api from "../api/client.js";
import { AuthProvider } from "../auth/AuthContext.jsx";
import LoginPage from "./LoginPage.jsx";

vi.mock("../api/client.js", () => ({
  default: {
    post: vi.fn(),
  },
  TOKEN_STORAGE_KEY: "booking-token",
}));

describe("LoginPage", () => {
  beforeEach(() => {
    window.localStorage.clear();
    vi.clearAllMocks();
    api.post.mockResolvedValue({ data: { token: "test-jwt" } });
  });

  it("submits credentials and navigates after successful login", async () => {
    render(
      <AuthProvider>
        <MemoryRouter initialEntries={["/login"]}>
          <Routes>
            <Route path="/login" element={<LoginPage />} />
            <Route path="/" element={<p>Signed in</p>} />
          </Routes>
        </MemoryRouter>
      </AuthProvider>,
    );

    fireEvent.change(screen.getByLabelText("Email"), {
      target: { value: "user@example.com" },
    });
    fireEvent.change(screen.getByLabelText("Password"), {
      target: { value: "Password123!" },
    });
    fireEvent.click(screen.getByRole("button", { name: "Sign in" }));

    await waitFor(() => {
      expect(api.post).toHaveBeenCalledWith("/auth/login", {
        email: "user@example.com",
        password: "Password123!",
      });
    });
    expect(await screen.findByText("Signed in")).toBeTruthy();
  });

  it("showsDevelopmentAdminCredentials", () => {
    render(
      <AuthProvider>
        <MemoryRouter initialEntries={["/login"]}>
          <LoginPage />
        </MemoryRouter>
      </AuthProvider>,
    );

    expect(
      screen.getByText(/Demo admin credentials: admin@booking\.test \/ Admin@123/),
    ).toBeTruthy();
  });
});