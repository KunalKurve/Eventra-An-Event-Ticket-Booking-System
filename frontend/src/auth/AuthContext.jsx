import { createContext, useContext, useReducer } from "react";
import api, { TOKEN_STORAGE_KEY } from "../api/client.js";
import { authReducer, initialAuthState } from "./authReducer.js";

const AuthContext = createContext(null);

export function AuthProvider({ children }) {
  const [state, dispatch] = useReducer(authReducer, initialAuthState, () => {
    const token = localStorage.getItem(TOKEN_STORAGE_KEY);
    if (token) {
      return { token, isAuthenticated: true };
    }
    return initialAuthState;
  });

  async function login(email, password) {
    const response = await api.post("/auth/login", { email, password });
    const token = response.data.token;
    localStorage.setItem(TOKEN_STORAGE_KEY, token);
    dispatch({ type: "login", token });
    return token;
  }

  function logout() {
    localStorage.removeItem(TOKEN_STORAGE_KEY);
    dispatch({ type: "logout" });
  }

  const value = {
    token: state.token,
    isAuthenticated: state.isAuthenticated,
    login,
    logout,
  };

  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>;
}

export function useAuth() {
  const context = useContext(AuthContext);
  if (context === null) {
    throw new Error("useAuth must be used inside an AuthProvider");
  }
  return context;
}