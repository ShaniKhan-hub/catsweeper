package com.catsweeper.model;

/** Numeric tile — shows how many adjacent tiles contain traps (1..8). */
public class NumberTile extends Tile {

    private final int adjacentTraps;

    public NumberTile(int row, int col, int adjacentTraps) {
        super(row, col);
        this.adjacentTraps = adjacentTraps;
    }

    public int getAdjacentTraps() { return adjacentTraps; }

    @Override public String getSymbol() { return String.valueOf(adjacentTraps); }
    @Override public String getType()   { return "NUMBER"; }

    /** Higher numbers = riskier reveal = more points. */
    @Override
    public int getScoreValue() { return adjacentTraps * 5; }
}
