package com.catsweeper.manager;

import com.catsweeper.model.Game;
import com.catsweeper.model.GameStatus;
import com.catsweeper.model.Tile;
import com.catsweeper.model.interfaces.PowerUp;
import org.springframework.stereotype.Component;

/**
 * Hosts the catalog of in-game power-ups. Each is a concrete strategy
 * implementing {@link PowerUp}. Demonstrates POLYMORPHISM — service code
 * calls {@code activate(game)} without knowing which power-up it has.
 */
@Component
public class PowerUpManager {

    /** Reveals one guaranteed-safe random tile. Uses 3 per game. */
    public static class CatTreat implements PowerUp {
        @Override public String getName()        { return "Cat Treat"; }
        @Override public String getDescription() { return "Reveals a guaranteed safe tile."; }
        @Override public int getRemainingUses()  { return -1; /* tracked on Game */ }

        @Override
        public boolean canActivate(Game g) {
            return g.getStatus() == GameStatus.IN_PROGRESS && g.getCatTreatsUsed() < 3;
        }

        @Override
        public boolean activate(Game g) {
            if (!canActivate(g)) return false;
            Tile safe = g.getBoard().findRandomSafeTile();
            if (safe == null) return false;
            g.getBoard().reveal(safe.getRow(), safe.getCol());
            g.useCatTreat();
            g.log("CAT_TREAT@" + safe.getRow() + "," + safe.getCol());
            return true;
        }
    }

    /**
     * Lucky Paw is a passive modifier — when an actual trap is hit and
     * the player has Lucky Paw enabled, there's a 25% chance of survival
     * (consuming a life if Nine Lives is on, otherwise just no-ops once).
     * Implementation lives in {@code GameService.handleTrapHit}; here we
     * expose it for UI display.
     */
    public static class LuckyPaw implements PowerUp {
        @Override public String getName()        { return "Lucky Paw"; }
        @Override public String getDescription() { return "Small chance to dodge a trap."; }
        @Override public int getRemainingUses()  { return -1; }
        @Override public boolean canActivate(Game g) { return g.isLuckyPawEnabled(); }
        @Override public boolean activate(Game g) { return g.isLuckyPawEnabled(); }
    }

    public CatTreat catTreat() { return new CatTreat(); }
    public LuckyPaw luckyPaw() { return new LuckyPaw(); }
}
