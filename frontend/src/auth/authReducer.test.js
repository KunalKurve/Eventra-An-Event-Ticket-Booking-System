import assert from "node:assert/strict";
import test from "node:test";
import { authReducer, initialAuthState } from "./authReducer.js";
import { attachAuthToken } from "../api/client.js";

test("login state keeps the JWT and request attaches it as a bearer token", () => {
  globalThis.localStorage = {
    getItem(key) {
      return key === "booking-token" ? "test-jwt" : null;
    },
  };

  const loggedInState = authReducer(initialAuthState, {
    type: "login",
    token: "test-jwt",
  });
  assert.deepEqual(loggedInState, { token: "test-jwt", isAuthenticated: true });

  const request = attachAuthToken({ headers: {} });
  assert.equal(request.headers.Authorization, "Bearer test-jwt");

  const loggedOutState = authReducer(loggedInState, { type: "logout" });
  assert.deepEqual(loggedOutState, { token: null, isAuthenticated: false });
});