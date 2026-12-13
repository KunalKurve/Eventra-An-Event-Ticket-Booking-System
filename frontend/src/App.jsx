import { BrowserRouter, Link, Navigate, Route, Routes } from "react-router-dom";
import { useAuth } from "./auth/AuthContext.jsx";
import LoginPage from "./pages/LoginPage.jsx";

export default function App() {
  const { isAuthenticated, logout } = useAuth();

  return (
    <BrowserRouter>
      <Routes>
        <Route path="/login" element={<LoginPage />} />
        <Route
          path="/register"
          element={
            <main className="mx-auto max-w-3xl p-8">
              <p className="text-slate-700">Registration page is coming next.</p>
              <Link className="mt-4 inline-block text-indigo-600" to="/login">
                Back to sign in
              </Link>
            </main>
          }
        />
        <Route
          path="/"
          element={
            isAuthenticated ? (
              <main className="mx-auto max-w-3xl p-8">
                <h1 className="text-3xl font-bold">Event Booking</h1>
                <p className="mt-4">You are signed in.</p>
                <button
                  className="mt-4 rounded bg-slate-900 px-4 py-2 text-white"
                  onClick={logout}
                  type="button"
                >
                  Log out
                </button>
              </main>
            ) : (
              <Navigate replace to="/login" />
            )
          }
        />
        <Route path="*" element={<Navigate replace to="/" />} />
      </Routes>
    </BrowserRouter>
  );
}