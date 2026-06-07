package com.catsweeper.model;

/**
 * Cat-themed difficulty modes. Each mode encapsulates board dimensions and
 * trap density so the {@code DifficultyManager} can build a board without
 * branching on string literals everywhere.
 */
public enum Difficulty {
    KITTEN(9, 9, 10),       // Easy
    HOUSE_CAT(13, 13, 25),  // Medium
    TIGER(16, 16, 50),      // Hard
    CHAOS_CAT(20, 24, 99);  // Expert

    private final int rows;
    private final int cols;
    private final int traps;

    Difficulty(int rows, int cols, int traps) {
        this.rows = rows;
        this.cols = cols;
        this.traps = traps;
    }

    public int getRows()  { return rows; }
    public int getCols()  { return cols; }
    public int getTraps() { return traps; }
}
