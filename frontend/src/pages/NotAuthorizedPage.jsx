import { Link } from "react-router-dom";

export default function NotAuthorizedPage() {
  return (
    <main className="mx-auto max-w-3xl px-4 py-16 text-center sm:px-6 lg:px-8">
      <h1 className="text-3xl font-bold text-slate-900">Not authorized</h1>
      <p className="mt-3 text-slate-600">You do not have permission to view this page.</p>
      <Link className="mt-6 inline-block font-medium text-indigo-600 hover:text-indigo-500" to="/events">
        Return to events
      </Link>
    </main>
  );
}