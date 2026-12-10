import { useCallback, useEffect, useState } from "react";
import { api } from "../api.js";
import { useAuth } from "../AuthContext.jsx";
import Alert from "../components/Alert.jsx";

const money = (n) => `₹${Number(n).toFixed(2)}`;
const when = (iso) => (iso ? new Date(iso).toLocaleString() : "");

export default function Bookings() {
  const { user } = useAuth();
  const [rows, setRows] = useState([]);
  const [error, setError] = useState("");
  const [notice, setNotice] = useState("");

  const load = useCallback(async () => {
    try {
      setRows(await api.bookings());
      setError("");
    } catch (err) {
      setError(err.message);
    }
  }, []);

  useEffect(() => {
    load();
  }, [load]);

  async function cancel(pnr) {
    if (!window.confirm(`Cancel booking ${pnr}?`)) return;
    setNotice("");
    try {
      await api.cancel(pnr);
      setNotice(`Booking ${pnr} cancelled and seats restored.`);
      load();
    } catch (err) {
      setError(err.message);
    }
  }

  return (
    <>
      <h2>{user.role === "ADMIN" ? "All bookings" : "My bookings"}</h2>
      <Alert>{error}</Alert>
      <Alert type="success">{notice}</Alert>
      <div className="table-wrap">
        <table>
          <thead>
            <tr>
              <th>PNR</th>
              {user.role === "ADMIN" && <th>User</th>}
              <th>Passenger</th><th>Train</th><th>Seats</th><th>Total</th><th>Status</th><th>Booked at</th><th></th>
            </tr>
          </thead>
          <tbody>
            {rows.map((b) => (
              <tr key={b.pnr}>
                <td>{b.pnr}</td>
                {user.role === "ADMIN" && <td>{b.username}</td>}
                <td>{b.passengerName}</td>
                <td>{b.trainNumber} {b.trainName}</td>
                <td>{b.seats}</td>
                <td>{money(b.totalFare)}</td>
                <td><span className={`badge ${b.status.toLowerCase()}`}>{b.status}</span></td>
                <td>{when(b.bookedAt)}</td>
                <td>
                  {b.status === "CONFIRMED" && (
                    <button className="danger" onClick={() => cancel(b.pnr)}>Cancel</button>
                  )}
                </td>
              </tr>
            ))}
            {rows.length === 0 && (
              <tr><td colSpan="9" className="muted">No bookings yet.</td></tr>
            )}
          </tbody>
        </table>
      </div>
    </>
  );
}
