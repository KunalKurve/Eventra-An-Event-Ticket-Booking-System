import { BrowserRouter, Link, Navigate, Outlet, Route, Routes } from "react-router-dom";
import { useAuth } from "./auth/AuthContext.jsx";
import LoginPage from "./pages/LoginPage.jsx";
import RegisterPage from "./pages/RegisterPage.jsx";
import EventsPage from "./pages/EventsPage.jsx";
import BookingsPage from "./pages/BookingsPage.jsx";
import AdminEventsPage from "./pages/AdminEventsPage.jsx";
import NotAuthorizedPage from "./pages/NotAuthorizedPage.jsx";

function AuthenticatedLayout() {
  const { logout, role } = useAuth();

  return (
    <div className="min-h-screen bg-slate-100">
      <header className="border-b border-slate-200 bg-white">
        <div className="mx-auto flex max-w-7xl flex-wrap items-center justify-between gap-4 px-4 py-4 sm:px-6 lg:px-8">
          <Link className="text-lg font-bold text-slate-900" to="/events">
            Event Booking
          </Link>
          <nav className="flex flex-wrap items-center gap-4 text-sm font-medium text-slate-600">
            <Link className="hover:text-indigo-600" to="/events">Events</Link>
            <Link className="hover:text-indigo-600" to="/bookings">My Bookings</Link>
            {role === "ADMIN" && <Link className="hover:text-indigo-600" to="/admin">Admin</Link>}
            <button className="text-slate-900 hover:text-indigo-600" onClick={logout} type="button">
              Log out
            </button>
          </nav>
        </div>
      </header>
      <Outlet />
    </div>
  );
}

export default function App() {
  const { isAuthenticated, role } = useAuth();

  return (
    <BrowserRouter>
      <Routes>
        <Route path="/login" element={<LoginPage />} />
        <Route path="/register" element={<RegisterPage />} />
        <Route
          path="/"
          element={isAuthenticated ? <AuthenticatedLayout /> : <Navigate replace to="/login" />}
        >
          <Route index element={<Navigate replace to="/events" />} />
          <Route path="events" element={<EventsPage />} />
          <Route path="bookings" element={<BookingsPage />} />
          <Route
            path="admin"
            element={role === "ADMIN" ? <AdminEventsPage /> : <NotAuthorizedPage />}
          />
        </Route>
        <Route path="*" element={<Navigate replace to={isAuthenticated ? "/events" : "/login"} />} />
      </Routes>
    </BrowserRouter>
  );
}