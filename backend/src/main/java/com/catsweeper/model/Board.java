package com.catsweeper.model;

import com.catsweeper.model.interfaces.Savable;

import java.util.*;

/**
 * The 2-D playing field. Owns trap placement, recursive reveal, chord logic,
 * and "first-click safety" replanting. All mutating operations return
 * structured results so the service layer can audit what changed without
 * needing to re-diff the entire grid.
 *
 * <p>Encapsulates its grid; outside callers can only observe via
 * {@link #getTile(int,int)} and operate via the high-level methods.
 */
public class Board implements Savable {

    private final int rows;
    private final int cols;
    private final int trapCount;
    private final Tile[][] grid;
    private boolean firstClickHandled = false;
    private final long seed;
    private final Random rng;

    public Board(int rows, int cols, int trapCount, Long seed) {
        this.rows = rows;
        this.cols = cols;
        this.trapCount = Math.min(trapCount, rows * cols - 9); // leave room for safe first click
        this.seed = seed != null ? seed : System.nanoTime();
        this.rng = new Random(this.seed);
        this.grid = new Tile[rows][cols];
        // Start every cell as Empty; traps + numbers are assigned on first click.
        for (int r = 0; r < rows; r++)
            for (int c = 0; c < cols; c++)
                grid[r][c] = new EmptyTile(r, c);
    }

    public int  getRows()      { return rows; }
    public int  getCols()      { return cols; }
    public int  getTrapCount() { return trapCount; }
    public long getSeed()      { return seed; }

    public Tile getTile(int r, int c) {
        if (!inBounds(r, c)) return null;
        return grid[r][c];
    }

    public boolean isFirstClickHandled() { return firstClickHandled; }

    /* ---------------------------------------------------------------- */
    /*                       BOARD GENERATION                           */
    /* ---------------------------------------------------------------- */

    /**
     * First-click safety: places traps AFTER the first click is known, so
     * the clicked tile and its 8 neighbors are guaranteed safe.
     */
    public void plantTraps(int safeRow, int safeCol) {
        Set<Long> safeZone = new HashSet<>();
        for (int dr = -1; dr <= 1; dr++)
            for (int dc = -1; dc <= 1; dc++) {
                int r = safeRow + dr, c = safeCol + dc;
                if (inBounds(r, c)) safeZone.add(key(r, c));
            }

        List<int[]> candidates = new ArrayList<>();
        for (int r = 0; r < rows; r++)
            for (int c = 0; c < cols; c++)
                if (!safeZone.contains(key(r, c))) candidates.add(new int[]{r, c});

        Collections.shuffle(candidates, rng);
        int placed = 0;
        for (int[] rc : candidates) {
            if (placed >= trapCount) break;
            grid[rc[0]][rc[1]] = new TrapTile(rc[0], rc[1]);
            placed++;
        }

        // Now compute number tiles around traps.
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                if (grid[r][c] instanceof TrapTile) continue;
                int n = countAdjacentTraps(r, c);
                if (n > 0) grid[r][c] = new NumberTile(r, c, n);
                // else keep EmptyTile
            }
        }
        firstClickHandled = true;
    }

    private int countAdjacentTraps(int r, int c) {
        int n = 0;
        for (int dr = -1; dr <= 1; dr++)
            for (int dc = -1; dc <= 1; dc++) {
                if (dr == 0 && dc == 0) continue;
                Tile t = getTile(r + dr, c + dc);
                if (t != null && t.isTrap()) n++;
            }
        return n;
    }

    private boolean inBounds(int r, int c) {
        return r >= 0 && r < rows && c >= 0 && c < cols;
    }

    private long key(int r, int c) { return ((long) r << 32) | (c & 0xffffffffL); }

    /* ---------------------------------------------------------------- */
    /*                            ACTIONS                               */
    /* ---------------------------------------------------------------- */

    public static class RevealResult {
        public final List<Tile> revealed = new ArrayList<>();
        public boolean hitTrap = false;
        public Tile trapTile = null;
    }

    /**
     * Reveal a tile. If it has zero adjacent traps, flood-fill recursively
     * (iteratively, to avoid stack issues on huge boards).
     */
    public RevealResult reveal(int r, int c) {
        RevealResult res = new RevealResult();
        Tile start = getTile(r, c);
        if (start == null || start.isRevealed() || start.isFlagged()) return res;

        // First click triggers planting
        if (!firstClickHandled) plantTraps(r, c);
        // re-fetch — start may have been replaced by a NumberTile or EmptyTile
        start = getTile(r, c);

        if (start.isTrap()) {
            start.reveal();
            res.hitTrap = true;
            res.trapTile = start;
            res.revealed.add(start);
            return res;
        }

        Deque<Tile> stack = new ArrayDeque<>();
        stack.push(start);
        while (!stack.isEmpty()) {
            Tile t = stack.pop();
            if (t.isRevealed() || t.isFlagged()) continue;
            t.reveal();
            res.revealed.add(t);
            if (t instanceof EmptyTile) {
                for (int dr = -1; dr <= 1; dr++)
                    for (int dc = -1; dc <= 1; dc++) {
                        if (dr == 0 && dc == 0) continue;
                        Tile nb = getTile(t.getRow() + dr, t.getCol() + dc);
                        if (nb != null && !nb.isRevealed() && !nb.isFlagged() && !nb.isTrap()) {
                            stack.push(nb);
                        }
                    }
            }
        }
        return res;
    }

    /**
     * Chording: if the player clicks a revealed number whose adjacent flag
     * count equals the number, reveal all unflagged neighbors. Mistakes
     * (wrong flags) end the game.
     */
    public RevealResult chord(int r, int c) {
        RevealResult res = new RevealResult();
        Tile t = getTile(r, c);
        if (!(t instanceof NumberTile) || !t.isRevealed()) return res;
        int needed = ((NumberTile) t).getAdjacentTraps();
        int flags = 0;
        List<Tile> toReveal = new ArrayList<>();
        for (int dr = -1; dr <= 1; dr++)
            for (int dc = -1; dc <= 1; dc++) {
                if (dr == 0 && dc == 0) continue;
                Tile nb = getTile(r + dr, c + dc);
                if (nb == null) continue;
                if (nb.isFlagged()) flags++;
                else if (!nb.isRevealed()) toReveal.add(nb);
            }
        if (flags != needed) return res;
        for (Tile nb : toReveal) {
            RevealResult sub = reveal(nb.getRow(), nb.getCol());
            res.revealed.addAll(sub.revealed);
            if (sub.hitTrap) {
                res.hitTrap = true;
                res.trapTile = sub.trapTile;
            }
        }
        return res;
    }

    public boolean toggleFlag(int r, int c) {
        Tile t = getTile(r, c);
        if (t == null || t.isRevealed()) return false;
        t.toggleFlag();
        return true;
    }

    /** Reveals every trap — used on game-over. */
    public void revealAllTraps() {
        for (int r = 0; r < rows; r++)
            for (int c = 0; c < cols; c++)
                if (grid[r][c].isTrap()) grid[r][c].reveal();
    }

    /** True iff every non-trap tile has been revealed. */
    public boolean isWon() {
        if (!firstClickHandled) return false;
        for (int r = 0; r < rows; r++)
            for (int c = 0; c < cols; c++) {
                Tile t = grid[r][c];
                if (!t.isTrap() && !t.isRevealed()) return false;
            }
        return true;
    }

    public int countFlags() {
        int n = 0;
        for (int r = 0; r < rows; r++)
            for (int c = 0; c < cols; c++)
                if (grid[r][c].isFlagged()) n++;
        return n;
    }

    public int countRevealedSafe() {
        int n = 0;
        for (int r = 0; r < rows; r++)
            for (int c = 0; c < cols; c++)
                if (grid[r][c].isRevealed() && !grid[r][c].isTrap()) n++;
        return n;
    }

    /** Pick a random unrevealed safe tile — used by Cat Treat power-up. */
    public Tile findRandomSafeTile() {
        List<Tile> options = new ArrayList<>();
        for (int r = 0; r < rows; r++)
            for (int c = 0; c < cols; c++) {
                Tile t = grid[r][c];
                if (!t.isRevealed() && !t.isTrap() && !t.isFlagged()) options.add(t);
            }
        if (options.isEmpty()) return null;
        return options.get(rng.nextInt(options.size()));
    }

    /* ---------------------------------------------------------------- */
    /*                            SAVABLE                               */
    /* ---------------------------------------------------------------- */

    @Override
    public Map<String, Object> toSnapshot() {
        Map<String, Object> snap = new LinkedHashMap<>();
        snap.put("rows", rows);
        snap.put("cols", cols);
        snap.put("trapCount", trapCount);
        snap.put("seed", seed);
        snap.put("firstClickHandled", firstClickHandled);

        List<Map<String, Object>> tiles = new ArrayList<>();
        for (int r = 0; r < rows; r++)
            for (int c = 0; c < cols; c++) {
                Tile t = grid[r][c];
                Map<String, Object> td = new LinkedHashMap<>();
                td.put("r", r); td.put("c", c);
                td.put("type", t.getType());
                td.put("revealed", t.isRevealed());
                td.put("flagged", t.isFlagged());
                if (t instanceof NumberTile) td.put("n", ((NumberTile) t).getAdjacentTraps());
                if (t instanceof TrapTile)   td.put("kind", ((TrapTile) t).getKind().name());
                tiles.add(td);
            }
        snap.put("tiles", tiles);
        return snap;
    }

    @Override
    @SuppressWarnings("unchecked")
    public void fromSnapshot(Map<String, Object> snap) {
        this.firstClickHandled = (boolean) snap.getOrDefault("firstClickHandled", false);
        List<Map<String, Object>> tiles = (List<Map<String, Object>>) snap.get("tiles");
        if (tiles == null) return;
        for (Map<String, Object> td : tiles) {
            int r = ((Number) td.get("r")).intValue();
            int c = ((Number) td.get("c")).intValue();
            String type = (String) td.get("type");
            Tile t;
            switch (type) {
                case "TRAP":
                    t = new TrapTile(r, c);
                    break;
                case "NUMBER":
                    t = new NumberTile(r, c, ((Number) td.get("n")).intValue());
                    break;
                default:
                    t = new EmptyTile(r, c);
            }
            if (Boolean.TRUE.equals(td.get("revealed"))) t.reveal();
            if (Boolean.TRUE.equals(td.get("flagged"))) t.toggleFlag();
            grid[r][c] = t;
        }
    }
}
