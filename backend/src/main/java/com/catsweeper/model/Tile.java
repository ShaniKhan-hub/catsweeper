package com.catsweeper.model;

import com.catsweeper.model.interfaces.Scorable;

/**
 * Abstract base class for every tile on the board.
 * <p>
 * Demonstrates ENCAPSULATION (private state with controlled accessors),
 * ABSTRACTION (the {@link #reveal()} contract is defined here but each
 * subclass decides what revealing means), and is the root of the
 * INHERITANCE hierarchy: {@link EmptyTile}, {@link NumberTile},
 * {@link TrapTile}.
 */
public abstract class Tile implements Scorable {

    private final int row;
    private final int col;
    private boolean revealed;
    private boolean flagged;

    protected Tile(int row, int col) {
        this.row = row;
        this.col = col;
        this.revealed = false;
        this.flagged = false;
    }

    public int getRow() { return row; }
    public int getCol() { return col; }
    public boolean isRevealed() { return revealed; }
    public boolean isFlagged()  { return flagged; }

    /** Toggle the player's flag/paw marker on this tile. */
    public void toggleFlag() {
        if (!revealed) flagged = !flagged;
    }

    /**
     * Subclasses define what happens on reveal — empty cascades, number
     * tiles stop, traps end the game. Returns {@code true} if the reveal
     * was newly performed (vs. already revealed).
     */
    public boolean reveal() {
        if (revealed || flagged) return false;
        revealed = true;
        return true;
    }

    /** Force-clear flag (used by chord / unflag in safe scenarios). */
    public void clearFlag() { this.flagged = false; }

    /** Single-character symbol for compact serialization / debugging. */
    public abstract String getSymbol();

    /** Tile category for the frontend renderer. */
    public abstract String getType();

    /** Polymorphic — {@link TrapTile} returns true; others false. */
    public boolean isTrap() { return false; }

    /** {@link Scorable} default; overridden where it matters. */
    @Override
    public int getScoreValue() { return 0; }
}
