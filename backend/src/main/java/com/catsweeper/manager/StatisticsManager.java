package com.catsweeper.manager;

import com.catsweeper.model.Game;
import com.catsweeper.model.GameStatus;
import com.catsweeper.model.Player;
import org.springframework.stereotype.Component;

/** Records per-game outcomes onto a {@link Player}. */
@Component
public class StatisticsManager {

    public void apply(Player player, Game game) {
        long secs = game.getElapsedSeconds();
        if (game.getStatus() == GameStatus.WON) {
            player.recordWin(game.getDifficulty(), secs);
        } else if (game.getStatus() == GameStatus.LOST) {
            player.recordLoss(game.getDifficulty(), secs);
        }
        player.recordTilesRevealed(game.getBoard().countRevealedSafe());
    }
}
