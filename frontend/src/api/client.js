import axios from "axios";

export const TOKEN_STORAGE_KEY = "booking-token";

export function attachAuthToken(config) {
  const token = localStorage.getItem(TOKEN_STORAGE_KEY);
  if (token) {
    config.headers = config.headers || {};
    config.headers.Authorization = `Bearer ${token}`;
  }
  return config;
}

const api = axios.create({
  baseURL: import.meta.env?.VITE_API_BASE_URL
    ? import.meta.env.VITE_API_BASE_URL
    : "/api",
});

api.interceptors.request.use(attachAuthToken);

export default api;