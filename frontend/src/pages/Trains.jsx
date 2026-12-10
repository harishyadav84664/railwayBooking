import { useCallback, useEffect, useState } from "react";
import { api } from "../api.js";
import { useAuth } from "../AuthContext.jsx";
import Alert from "../components/Alert.jsx";

const money = (n) => `₹${Number(n).toFixed(2)}`;

export default function Trains() {
  const { user } = useAuth();
  const [search, setSearch] = useState("");
  const [trains, setTrains] = useState([]);
  const [error, setError] = useState("");
  const [notice, setNotice] = useState("");
  const [selected, setSelected] = useState(null); // train being booked
  const [passenger, setPassenger] = useState("");
  const [seats, setSeats] = useState(1);
  const [busy, setBusy] = useState(false);

  const load = useCallback(async (term) => {
    try {
      setTrains(await api.trains(term));
      setError("");
    } catch (err) {
      setError(err.message);
    }
  }, []);

  useEffect(() => {
    load("");
  }, [load]);

  function startBooking(train) {
    setSelected(train);
    setPassenger("");
    setSeats(1);
    setNotice("");
    setError("");
  }

  async function confirmBooking(e) {
    e.preventDefault();
    setBusy(true);
    setError("");
    try {
      const b = await api.book(passenger, selected.trainNumber, Number(seats));
      setNotice(`Booking confirmed! PNR ${b.pnr} - total ${money(b.totalFare)}.`);
      setSelected(null);
      load(search);
    } catch (err) {
      setError(err.message);
    } finally {
      setBusy(false);
    }
  }

  return (
    <>
      <h2>Search trains</h2>
      <form className="row" onSubmit={(e) => { e.preventDefault(); load(search); }}>
        <input
          placeholder="Train number, name, source or destination"
          value={search}
          onChange={(e) => setSearch(e.target.value)}
        />
        <button>Search</button>
      </form>

      <Alert>{error}</Alert>
      <Alert type="success">{notice}</Alert>

      {selected && (
        <form className="card" onSubmit={confirmBooking}>
          <h3>Book {selected.trainNumber} - {selected.trainName}</h3>
          <p className="muted">{selected.source} → {selected.destination} · {money(selected.fare)} per seat · {selected.availableSeats} seats left</p>
          <label>Passenger name
            <input value={passenger} onChange={(e) => setPassenger(e.target.value)} maxLength={100} required autoFocus />
          </label>
          <label>Seats
            <input type="number" min="1" max={Math.max(1, selected.availableSeats)} value={seats} onChange={(e) => setSeats(e.target.value)} required />
          </label>
          <p>Total: <strong>{money(selected.fare * (Number(seats) || 0))}</strong></p>
          <div className="row">
            <button disabled={busy}>{busy ? "Booking…" : "Confirm booking"}</button>
            <button type="button" className="secondary" onClick={() => setSelected(null)}>Cancel</button>
          </div>
        </form>
      )}

      <div className="table-wrap">
        <table>
          <thead>
            <tr><th>No.</th><th>Name</th><th>From</th><th>To</th><th>Seats left</th><th>Fare</th><th></th></tr>
          </thead>
          <tbody>
            {trains.map((t) => (
              <tr key={t.trainNumber}>
                <td>{t.trainNumber}</td>
                <td>{t.trainName}</td>
                <td>{t.source}</td>
                <td>{t.destination}</td>
                <td>{t.availableSeats} / {t.totalSeats}</td>
                <td>{money(t.fare)}</td>
                <td>
                  <button disabled={t.availableSeats === 0 || user.role === "ADMIN"} onClick={() => startBooking(t)}>
                    {t.availableSeats === 0 ? "Full" : "Book"}
                  </button>
                </td>
              </tr>
            ))}
            {trains.length === 0 && (
              <tr><td colSpan="7" className="muted">No trains found.</td></tr>
            )}
          </tbody>
        </table>
      </div>
    </>
  );
}
