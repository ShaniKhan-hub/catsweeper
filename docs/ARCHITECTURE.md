# Catsweeper — Architecture

Catsweeper is a single product split into two cleanly separated layers:

```
┌────────────────────┐    HTTP / JSON     ┌────────────────────────┐
│  React + Vite UI   │  ───────────────▶  │  Java Spring Boot API  │
│  (rendering only)  │  ◀───────────────  │  (all game logic, OOP) │
└────────────────────┘                    └────────────────────────┘
                                              │
                                              ▼
                                       ┌──────────────┐
                                       │ InMemoryStore │
                                       │ (swap → JPA)  │
                                       └──────────────┘
```

The frontend never decides game truth — it requests state changes (`reveal`, `flag`, `chord`, `cat treat`, `pause`) and renders whatever the backend says is current. This means the same backend can power a future native mobile build, a multiplayer race mode, or a CLI client without rewriting the rules.

## Layered backend

| Layer | Files | Responsibility |
|-------|-------|----------------|
| **Controller** | `controller/*` | Translates HTTP ↔ DTO, no business logic |
| **Service** | `service/*` | Orchestrates one user action end-to-end |
| **Manager** | `manager/*` | Cohesive units of game rules (score, difficulty, themes…) |
| **Model** | `model/*` | Domain types — Tile hierarchy, Board, Game, Player |
| **Repository** | `repository/*` | Pluggable persistence (currently in-memory) |
| **DTO** | `dto/*` | Pure JSON shapes the frontend depends on |

### Move flow (single click)

1. `GameController#move` receives `MoveRequest`.
2. `GameService#move` loads the `Game` (via `GameManager` or persisted snapshot).
3. The right action handler runs — e.g., `handleReveal` calls `Board#reveal`, which in turn handles first-click safety, plants traps, and runs the iterative flood-fill cascade.
4. `ScoreManager` scores the cascade; combo state lives on the `Game`.
5. If the game ended, `StatisticsManager`, `AchievementManager`, and `ThemeManager` apply their post-game effects on the `Player`.
6. `SaveManager` (which only knows the `Savable` interface) persists both the `Game` and the `Player`.
7. The response is a fresh `GameStateDTO`.

## Frontend structure

```
src/
├── api/client.js          ← thin fetch wrapper
├── context/GameContext    ← single React context owning game/profile/settings
├── hooks/                 ← useLongPress, useSound, useResponsive
├── components/            ← Board, Tile, HUD, Mascot, Modal, ButtonPaw …
├── pages/                 ← MainMenu, GamePage, SettingsPage, StatsPage, ThemesPage
├── utils/                 ← audio (WebAudio synth), storage, format
└── styles/index.css       ← Tailwind layers + cozy paper-grain theme
```

The context is the only place that touches `api/client.js`. Components stay declarative.

## Why an in-memory store

For a university-scale demo, an in-memory `ConcurrentHashMap` is plenty fast and removes the friction of installing a database to grade the project. Migration is a one-class swap because every persistence call already goes through `SaveManager` and the `Savable` interface — see `database/schema.sql` for the relational layout.
