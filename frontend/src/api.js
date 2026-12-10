const BASE = (import.meta.env.VITE_API_URL || "http://localhost:8080").replace(/\/$/, "");

let token = localStorage.getItem("token");
let onUnauthorized = () => {};

export function setToken(t) {
  token = t;
  if (t) localStorage.setItem("token", t);
  else localStorage.removeItem("token");
}

export function setUnauthorizedHandler(fn) {
  onUnauthorized = fn;
}

async function request(method, path, body) {
  const headers = {};
  if (body !== undefined) headers["Content-Type"] = "application/json";
  if (token) headers["Authorization"] = `Bearer ${token}`;

  let res;
  try {
    res = await fetch(`${BASE}/api${path}`, {
      method,
      headers,
      body: body !== undefined ? JSON.stringify(body) : undefined,
    });
  } catch {
    throw new Error("Cannot reach the server. Check that the backend is running.");
  }

  let data = null;
  const text = await res.text();
  if (text) {
    try {
      data = JSON.parse(text);
    } catch {
      data = null;
    }
  }

  if (!res.ok) {
    // a 401 on a protected call means the session expired
    if (res.status === 401 && token) onUnauthorized();
    throw new Error((data && data.error) || `Request failed (${res.status})`);
  }
  return data;
}

export const api = {
  register: (username, password) => request("POST", "/auth/register", { username, password }),
  login: (username, password) => request("POST", "/auth/login", { username, password }),
  logout: () => request("POST", "/auth/logout"),
  me: () => request("GET", "/auth/me"),

  trains: (search = "") => request("GET", `/trains?search=${encodeURIComponent(search)}`),
  addTrain: (train) => request("POST", "/trains", train),
  deleteTrain: (no) => request("DELETE", `/trains/${no}`),

  book: (passengerName, trainNumber, seats) =>
    request("POST", "/bookings", { passengerName, trainNumber, seats }),
  bookings: () => request("GET", "/bookings"),
  cancel: (pnr) => request("POST", `/bookings/${pnr}/cancel`),

  report: () => request("GET", "/admin/report"),
};
