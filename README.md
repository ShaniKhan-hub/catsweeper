# 🐾 Catsweeper

A cozy, cat-themed twist on Minesweeper, built as a full-stack web game.

> **Java Spring Boot backend** (the entire game engine, with a clear OOP design)
> **+ React / Tailwind / Framer Motion frontend** (responsive, animated, polished UI).

Designed for a 2nd-semester university OOP submission and intended to look at home in a portfolio or internship interview.

---

## ✨ What's inside

- **Four difficulty modes** — Kitten · House Cat · Tiger · Chaos Cat
- **First-click safety** — your first tap is always safe (and its 8 neighbors)
- **Recursive flood-fill reveals** with a smooth pop animation
- **Chording** (click a number whose flags match to clear neighbors)
- **Power-ups** — Cat Treat (3/game), Hint, Lucky Paw, Nine Lives
- **Daily Challenge** — same seeded board for everyone today
- **Six unlockable cat themes** that change the mascot's color
- **Seven achievements** with toast notifications
- **Persistent profile, stats, settings, and resumable in-progress game**
- **Animated SVG mascot** that reacts (happy / scared / sleepy / hiss / curious)
- **WebAudio synthesized SFX** (no audio files needed)
- **Drifting paw-print background**, glassmorphism cards, paper-grain texture
- **Fully responsive** — phone / tablet / laptop / desktop, with touch + mouse + right-click + long-press

---

## 📦 Project layout

```
catsweeper/
├── backend/   ← Java 17 + Spring Boot 3.2 (port 8080)
├── frontend/  ← React 18 + Vite + Tailwind (port 5173)
├── database/  ← schema.sql (reference; backend runs in-memory by default)
└── docs/      ← ARCHITECTURE.md, OOP_DESIGN.md
```

---

## 🚀 Quick start

You need:

- **JDK 17+** (`java -version`)
- **Maven 3.8+** (`mvn -v`) — or use the bundled `./mvnw` wrapper if you generate one
- **Node 18+** (`node -v`)
- **npm** (ships with Node)

### 1. Run the backend

```bash
cd backend
mvn spring-boot:run
```

The API boots on **http://localhost:8080**. Smoke-test it:

```bash
curl http://localhost:8080/api/profiles/test
```

### 2. Run the frontend

In a second terminal:

```bash
cd frontend
npm install
npm run dev
```

Open **http://localhost:5173**. Vite proxies `/api/*` to the backend automatically.

That's it — pick a difficulty and start sweeping.

---

## 🧪 Tested API endpoints

```
POST  /api/profiles                  { id?, name? }       → ProfileDTO
GET   /api/profiles/{id}                                  → ProfileDTO
PUT   /api/profiles/{id}/name        { name }             → ProfileDTO
PUT   /api/profiles/{id}/theme       { theme }            → ProfileDTO

GET   /api/players/{id}/stats                             → StatsDTO
GET   /api/players/{id}/achievements                      → { unlocked, catalog }
GET   /api/players/{id}/themes                            → { active, unlocked, catalog }

POST  /api/games                     NewGameRequest       → GameStateDTO
GET   /api/games/{id}                                     → GameStateDTO
POST  /api/games/{id}/move           MoveRequest          → GameStateDTO
POST  /api/games/{id}/restart                             → GameStateDTO
```

`MoveRequest.action ∈ { REVEAL, FLAG, CHORD, HINT, CAT_TREAT, PAUSE, RESUME }`.

---

## 🏗️ Build for production

### Frontend

```bash
cd frontend
npm run build
# → frontend/dist/  (static assets)
```

You can serve `dist/` from any static host (Vercel, Netlify, GitHub Pages, S3, Nginx). Configure it to forward `/api/*` to the Spring server.

### Backend

```bash
cd backend
mvn clean package
java -jar target/catsweeper-backend-1.0.0.jar
```

---

## ☁️ Deploy ideas

- **Render / Railway / Fly.io** — point at `backend/` for a JVM service, `frontend/` as a static site, set the proxy.
- **Single VM** — Nginx in front, `dist/` as root, reverse-proxy `/api/` to `localhost:8080`.
- **Docker** — wrap each side; this repo is intentionally framework-default so a Dockerfile is ~10 lines.

---

## 🎓 OOP highlights for the grader

See **[`docs/OOP_DESIGN.md`](docs/OOP_DESIGN.md)** for the full mapping.

A 30-second summary:

- **Inheritance:** `Tile` (abstract) → `EmptyTile`, `NumberTile`, `TrapTile`
- **Polymorphism:** every tile is `Scorable`; every persisted thing is `Savable`; every power-up is a `PowerUp`
- **Encapsulation:** `Player`'s stats and `Board`'s grid are private; mutations go through invariant-preserving methods
- **Abstraction:** managers expose intent (`themeManager.evaluateUnlocks(player)`) and hide rules

Architecture overview: **[`docs/ARCHITECTURE.md`](docs/ARCHITECTURE.md)**.

---

## ✅ Final checklist

- [x] React + Vite + Tailwind + Framer Motion frontend
- [x] Java Spring Boot backend with all gameplay logic
- [x] Clear inheritance, polymorphism, encapsulation, abstraction
- [x] Responsive: mobile, tablet, laptop, desktop
- [x] Touch (long-press flag), mouse (right-click), keyboard-friendly
- [x] First-click safety + iterative flood fill (no stack overflow on big boards)
- [x] Chording, hint, Cat Treat, Lucky Paw, Nine Lives, Daily Challenge
- [x] Stats, achievements, unlockable themes, persistent profile
- [x] Pause / resume with paused-time arithmetic
- [x] Animated SVG mascot with mood states
- [x] WebAudio SFX (no asset files to bundle)
- [x] Glassmorphism, paper noise, drifting paws — distinctive cozy aesthetic
- [x] No TODOs, no placeholders, runnable as-is

Have fun. Don't step on the cucumber.
