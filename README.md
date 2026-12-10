# Railway Reservation System - React + Spring Boot

Web version of the Swing/JDBC project.

```
backend/    Spring Boot 3 (Java 17) REST API + MySQL   -> deploy on Render / Railway / any Docker host
frontend/   React 18 + Vite                            -> deploy on Vercel
```

Vercel only hosts the **frontend**. The Java API and MySQL must run somewhere else; the frontend
talks to them through `VITE_API_URL`.

## Features
- Register / login (BCrypt passwords, bearer-token sessions that expire after 12 h)
- Search trains, book seats (seat count is locked in the database so two users cannot take the same last seat)
- Cancel a booking (seats are restored), booking history per user
- Admin: add / delete trains, see all bookings, summary report

## 1. Run locally

**Backend** (JDK 17, Maven, MySQL running)
```bash
cd backend
export DB_PASSWORD=your_mysql_password      # Windows PowerShell: $env:DB_PASSWORD="..."
mvn spring-boot:run
```
The database `railway_db` and all tables are created automatically, plus three sample trains and an
`admin` user. If you do not set `ADMIN_PASSWORD`, a random admin password is printed in the console
log on first start (look for "Created admin user").

**Frontend** (Node 18+)
```bash
cd frontend
cp .env.example .env        # points to http://localhost:8080
npm install
npm run dev                 # http://localhost:5173
```

## 2. Deploy

### a) MySQL
Create a hosted MySQL (Railway, Aiven, TiDB Cloud, PlanetScale-compatible...). Note host, port,
database, user and password.

### b) Backend (Render "Web Service" with Docker, or Railway)
Root directory `backend` (a `Dockerfile` is included). Environment variables:

| Variable | Example |
|---|---|
| `DB_URL` | `jdbc:mysql://HOST:PORT/DBNAME?useSSL=true&serverTimezone=UTC` (JDBC format, not `mysql://`) |
| `DB_USER` | `root` |
| `DB_PASSWORD` | `...` |
| `ADMIN_PASSWORD` | choose a strong password |
| `CORS_ORIGINS` | `https://your-app.vercel.app` (comma separated; `https://*.vercel.app` also works) |

Check `https://YOUR-BACKEND/api/health` returns `{"status":"ok"}`.

### c) Frontend on Vercel
1. Import the GitHub repo in Vercel.
2. **Root Directory:** `frontend`  - Framework preset: **Vite** - Build `npm run build` - Output `dist`.
3. Environment variable `VITE_API_URL` = your backend URL (no trailing slash).
4. Deploy, then put the Vercel URL into the backend's `CORS_ORIGINS` and redeploy the backend.

(`vercel.json` already rewrites all paths to `index.html` so page refreshes do not give 404.)

## REST API
| Method | Path | Notes |
|---|---|---|
| POST | `/api/auth/register` | `{username, password}` |
| POST | `/api/auth/login` | returns `{token, username, role}`; send `Authorization: Bearer <token>` afterwards |
| POST | `/api/auth/logout`, GET `/api/auth/me` | |
| GET | `/api/trains?search=` | |
| POST / DELETE | `/api/trains`, `/api/trains/{no}` | admin |
| POST / GET | `/api/bookings` | GET returns own bookings (admin: all) |
| POST | `/api/bookings/{pnr}/cancel` | owner or admin |
| GET | `/api/admin/report` | admin |

## Changes compared with the Swing version
- Passwords use BCrypt instead of unsalted SHA-256 (old password hashes are not compatible; users register again).
- No hard-coded `admin123`: set `ADMIN_PASSWORD` or use the generated one from the log.
- Server-side validation and JSON error messages instead of dialogs.
