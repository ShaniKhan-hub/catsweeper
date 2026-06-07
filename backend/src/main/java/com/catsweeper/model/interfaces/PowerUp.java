package com.catsweeper.model.interfaces;

import com.catsweeper.model.Game;

/**
 * Strategy-pattern interface for in-game abilities (Cat Treat, Lucky Paw, etc).
 * A power-up knows its name, how to apply itself, and whether it's currently
 * usable on the given game state.
 */
public interface PowerUp {
    String getName();

    String getDescription();

    /** True if this power-up can currently be activated. */
    boolean canActivate(Game game);

    /** Mutates the game in some defined way. Returns true on success. */
    boolean activate(Game game);

    /** Remaining uses; -1 = unlimited. */
    int getRemainingUses();
}
