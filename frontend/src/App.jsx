import { useAuth } from "./auth/AuthContext.jsx";

export default function App() {
  const { isAuthenticated, logout } = useAuth();

  return (
    <main className="mx-auto max-w-3xl p-8">
      <h1 className="text-3xl font-bold">Event Booking</h1>
      <p className="mt-4">
        {isAuthenticated ? "You are signed in." : "You are not signed in."}
      </p>
      {isAuthenticated && (
        <button className="mt-4 rounded bg-slate-900 px-4 py-2 text-white" onClick={logout}>
          Log out
        </button>
      )}
    </main>
  );
}