package com.catsweeper.model;

/** Tile with zero adjacent traps — its reveal triggers cascade flood-fill. */
public class EmptyTile extends Tile {

    public EmptyTile(int row, int col) {
        super(row, col);
    }

    @Override public String getSymbol()   { return "·"; }
    @Override public String getType()     { return "EMPTY"; }
    @Override public int    getScoreValue() { return 1; }
}
