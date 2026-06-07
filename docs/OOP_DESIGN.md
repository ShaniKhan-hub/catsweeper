# OOP Design — How Catsweeper demonstrates the four pillars

This document maps every classical OOP concept onto a concrete file in the
codebase, so a reviewer can verify the project at a glance.

## 1. Encapsulation

Private state, controlled mutators.

| Where | What is hidden |
|-------|----------------|
| `Tile.java` | `revealed`, `flagged` are private; only `reveal()` and `toggleFlag()` may change them, and `reveal()` enforces "can't re-reveal" and "flagged tiles are protected" rules. |
| `Board.java` | The grid is a private `Tile[][]`. Outside callers can read tiles via `getTile(r,c)` but cannot rearrange the grid; the only mutating entry points are `reveal`, `chord`, `toggleFlag`, `revealAllTraps`, and `plantTraps` — each enforcing invariants. |
| `Player.java` | Stat fields (`wins`, `losses`, `bestStreak`, `bestTimeSeconds`…) are private; the only ways to update them are `recordWin`, `recordLoss`, `recordTilesRevealed`, `recordFlagPlaced`, which keep derived values (`bestStreak`, `favoriteDifficulty`) consistent. |
| `Game.java` | Timer arithmetic (started, paused-accumulated, elapsed) is encapsulated in `pause()`, `resume()`, and `getElapsedSeconds()`. Callers can't accidentally double-count paused time. |

## 2. Inheritance

`Tile` is abstract. Three concrete subclasses extend it:

```
        Tile (abstract)
        /    |     \
EmptyTile  NumberTile  TrapTile
```

Each subclass:
- Provides its own `getSymbol()` and `getType()` (abstract methods on the base).
- Overrides `getScoreValue()` differently — empty tiles are worth 1, number tiles are worth `n × 5`, traps are worth 0.
- `TrapTile` overrides `isTrap()` to return `true`; the others inherit the default `false`.

The hierarchy is exercised by `Board#reveal`, which uses `instanceof EmptyTile` to know whether to cascade — the rest is delegated polymorphically.

## 3. Polymorphism

Three independent demonstrations:

1. **Score collection.** `ScoreManager#scoreReveal` accepts `List<Tile>` and calls `getScoreValue()` on each. Each subclass returns its own value — same call, different behavior. (Polymorphism via inheritance.)

2. **Persistence.** `SaveManager#save(String, String, Savable)` knows nothing about `Game` or `Player` — it sees only the `Savable` interface and calls `toSnapshot()`. Add a new persistable type and `SaveManager` doesn't change. (Polymorphism via interface.)

3. **Power-ups.** `PowerUp` is a strategy interface. `CatTreat` and `LuckyPaw` are concrete strategies. `GameService#handleCatTreat` calls `powerUpManager.catTreat().activate(game)` — the service doesn't branch on power-up names.

## 4. Abstraction

| Abstraction | Hides |
|-------------|-------|
| `Savable` interface | Whether storage is in-memory, JSON file, or a SQL row. |
| `Scorable` interface | How an item computes its point value. |
| `PowerUp` interface | Whether a power-up reveals a tile, dodges a trap, or shuffles the board. |
| `InMemoryStore` (behind `SaveManager`) | The concrete persistence engine — the rest of the app only sees `save/load` calls. |
| Manager classes (`ThemeManager`, `AchievementManager`, …) | The rules and catalogs — services call `evaluateUnlocks(player)` and don't care about the predicates inside. |

## Bonus design choices worth pointing out

- **Open/closed principle** — `AchievementManager` registers achievements as `(Achievement, BiPredicate<Player, Game>)` pairs in its constructor. Adding a new achievement is a one-line change.
- **First-click safety** — `Board#plantTraps(safeRow, safeCol)` runs after the first click is known, guaranteeing the clicked cell and its 8 neighbors are trap-free. This is impossible to do correctly if traps are placed at construction time.
- **Iterative flood fill** — `Board#reveal` uses an explicit `Deque` instead of recursion, so Chaos Cat (20×24, 99 traps, large empty regions) can't blow the JVM stack.
- **Pluggable seed** — `Board` takes an optional `seed`, used by Daily Challenge mode so all players see the same board on a given calendar day.
