import { Link, NavLink, useNavigate } from "react-router-dom";
import { useAuth } from "../AuthContext.jsx";

export default function Navbar() {
  const { user, logout } = useAuth();
  const navigate = useNavigate();

  async function handleLogout() {
    await logout();
    navigate("/login");
  }

  return (
    <header className="nav">
      <Link to="/" className="brand">🚆 Railway Reservation</Link>
      {user && (
        <nav>
          <NavLink to="/" end>Trains</NavLink>
          <NavLink to="/bookings">{user.role === "ADMIN" ? "All bookings" : "My bookings"}</NavLink>
          {user.role === "ADMIN" && <NavLink to="/admin">Admin</NavLink>}
          <span className="user">{user.username} ({user.role})</span>
          <button className="link" onClick={handleLogout}>Logout</button>
        </nav>
      )}
    </header>
  );
}
