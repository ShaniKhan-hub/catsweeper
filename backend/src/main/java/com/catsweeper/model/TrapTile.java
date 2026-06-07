package com.catsweeper.model;

import java.util.Random;

/**
 * Cat-themed mine. Each trap has a flavor (DOG, VACUUM, CUCUMBER, ...)
 * chosen at creation time so the frontend can render distinct icons.
 */
public class TrapTile extends Tile {

    public enum Kind {
        DOG, VACUUM, CUCUMBER, WATER, ALARM, CARRIER
    }

    private static final Kind[] KINDS = Kind.values();
    private static final Random RNG = new Random();

    private final Kind kind;

    public TrapTile(int row, int col) {
        super(row, col);
        this.kind = KINDS[RNG.nextInt(KINDS.length)];
    }

    public Kind getKind() { return kind; }

    @Override public boolean isTrap()    { return true; }
    @Override public String  getSymbol() { return "✦"; }
    @Override public String  getType()   { return "TRAP"; }
    @Override public int     getScoreValue() { return 0; } // hitting a trap = no points
}
