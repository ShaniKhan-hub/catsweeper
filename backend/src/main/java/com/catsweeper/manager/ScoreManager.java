package com.catsweeper.manager;

import com.catsweeper.model.Game;
import com.catsweeper.model.Tile;
import com.catsweeper.model.interfaces.Scorable;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Centralizes scoring rules. Treats every {@link Tile} as a {@link Scorable},
 * applies a combo multiplier for chain reveals, and grants a difficulty + time
 * bonus on win. Encapsulates the math so {@link Game} stays simple.
 */
@Component
public class ScoreManager {

    public int scoreReveal(Game game, List<Tile> revealed) {
        int base = revealed.stream()
                .mapToInt(Scorable::getScoreValue)
                .sum();

        // Combo bonus: longer reveal cascades grow exponentially-ish (capped).
        if (revealed.size() >= 4) {
            game.incrementCombo();
            int comboBonus = (int) (base * Math.min(0.5 * game.getComboChainCount(), 2.0));
            base += comboBonus;
        } else if (revealed.size() == 1) {
            game.resetCombo();
        }
        return base;
    }

    public int winBonus(Game game) {
        long seconds = Math.max(1, game.getElapsedSeconds());
        int diffMul;
        switch (game.getDifficulty()) {
            case KITTEN:    diffMul = 100;  break;
            case HOUSE_CAT: diffMul = 250;  break;
            case TIGER:     diffMul = 600;  break;
            case CHAOS_CAT: diffMul = 1500; break;
            default: diffMul = 100;
        }
        // Faster wins = bigger bonus (decay curve).
        double timeFactor = 60.0 / (seconds + 30.0);
        return (int) (diffMul * (1 + timeFactor));
    }
}
