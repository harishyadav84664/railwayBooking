import { useCallback, useEffect, useState } from "react";
import { api } from "../api.js";
import Alert from "../components/Alert.jsx";

const EMPTY = { trainNumber: "", trainName: "", source: "", destination: "", totalSeats: "", fare: "" };

export default function Admin() {
  const [report, setReport] = useState(null);
  const [trains, setTrains] = useState([]);
  const [form, setForm] = useState(EMPTY);
  const [error, setError] = useState("");
  const [notice, setNotice] = useState("");

  const load = useCallback(async () => {
    try {
      const [r, t] = await Promise.all([api.report(), api.trains("")]);
      setReport(r);
      setTrains(t);
      setError("");
    } catch (err) {
      setError(err.message);
    }
  }, []);

  useEffect(() => {
    load();
  }, [load]);

  const set = (k) => (e) => setForm({ ...form, [k]: e.target.value });

  async function add(e) {
    e.preventDefault();
    setError("");
    setNotice("");
    try {
      await api.addTrain({
        trainNumber: Number(form.trainNumber),
        trainName: form.trainName,
        source: form.source,
        destination: form.destination,
        totalSeats: Number(form.totalSeats),
        fare: Number(form.fare),
      });
      setNotice("Train added.");
      setForm(EMPTY);
      load();
    } catch (err) {
      setError(err.message);
    }
  }

  async function remove(t) {
    if (!window.confirm(`Delete train ${t.trainNumber} - ${t.trainName}?`)) return;
    setError("");
    setNotice("");
    try {
      await api.deleteTrain(t.trainNumber);
      setNotice("Train deleted.");
      load();
    } catch (err) {
      setError(err.message);
    }
  }

  return (
    <>
      <h2>Admin dashboard</h2>
      <Alert>{error}</Alert>
      <Alert type="success">{notice}</Alert>

      {report && (
        <div className="stats">
          <div className="card stat"><strong>{report.users}</strong><span>Users</span></div>
          <div className="card stat"><strong>{report.trains}</strong><span>Trains</span></div>
          <div className="card stat"><strong>{report.bookings}</strong><span>Bookings</span></div>
          <div className="card stat"><strong>{report.confirmedBookings}</strong><span>Confirmed</span></div>
        </div>
      )}

      <form className="card" onSubmit={add}>
        <h3>Add train</h3>
        <div className="grid">
          <input placeholder="Train number" type="number" min="1" value={form.trainNumber} onChange={set("trainNumber")} required />
          <input placeholder="Train name" value={form.trainName} onChange={set("trainName")} maxLength={100} required />
          <input placeholder="Source" value={form.source} onChange={set("source")} maxLength={80} required />
          <input placeholder="Destination" value={form.destination} onChange={set("destination")} maxLength={80} required />
          <input placeholder="Total seats" type="number" min="1" value={form.totalSeats} onChange={set("totalSeats")} required />
          <input placeholder="Fare (₹)" type="number" min="0.01" step="0.01" value={form.fare} onChange={set("fare")} required />
        </div>
        <button>Add train</button>
      </form>

      <div className="table-wrap">
        <table>
          <thead>
            <tr><th>No.</th><th>Name</th><th>From</th><th>To</th><th>Seats</th><th>Fare</th><th></th></tr>
          </thead>
          <tbody>
            {trains.map((t) => (
              <tr key={t.trainNumber}>
                <td>{t.trainNumber}</td>
                <td>{t.trainName}</td>
                <td>{t.source}</td>
                <td>{t.destination}</td>
                <td>{t.availableSeats} / {t.totalSeats}</td>
                <td>₹{Number(t.fare).toFixed(2)}</td>
                <td><button className="danger" onClick={() => remove(t)}>Delete</button></td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>
    </>
  );
}
