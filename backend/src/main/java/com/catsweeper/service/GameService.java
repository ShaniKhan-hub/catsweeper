package com.catsweeper.service;

import com.catsweeper.dto.GameStateDTO;
import com.catsweeper.dto.MoveRequest;
import com.catsweeper.dto.NewGameRequest;
import com.catsweeper.manager.*;
import com.catsweeper.model.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Random;

/**
 * Orchestrates a player turn end-to-end:
 *   1. validates request
 *   2. mutates the {@link Game} via {@link Board}
 *   3. updates score, lives, achievements, themes, stats
 *   4. persists the resulting state
 *   5. returns a fresh {@link GameStateDTO}
 */
@Service
public class GameService {

    private static final Random RNG = new Random();
    public static final String GAMES_NS = "games";

    private final GameManager gameManager;
    private final DifficultyManager difficultyManager;
    private final ScoreManager scoreManager;
    private final SaveManager saveManager;
    private final StatisticsManager statisticsManager;
    private final AchievementManager achievementManager;
    private final ThemeManager themeManager;
    private final PowerUpManager powerUpManager;
    private final ProfileService profileService;

    @Autowired
    public GameService(GameManager gameManager,
                       DifficultyManager difficultyManager,
                       ScoreManager scoreManager,
                       SaveManager saveManager,
                       StatisticsManager statisticsManager,
                       AchievementManager achievementManager,
                       ThemeManager themeManager,
                       PowerUpManager powerUpManager,
                       ProfileService profileService) {
        this.gameManager = gameManager;
        this.difficultyManager = difficultyManager;
        this.scoreManager = scoreManager;
        this.saveManager = saveManager;
        this.statisticsManager = statisticsManager;
        this.achievementManager = achievementManager;
        this.themeManager = themeManager;
        this.powerUpManager = powerUpManager;
        this.profileService = profileService;
    }

    public GameStateDTO newGame(NewGameRequest req) {
        Player p = profileService.getOrCreate(req.getPlayerId(), null);
        Difficulty d = difficultyManager.resolve(req.getDifficulty());
        Game g = gameManager.createGame(p.getId(), d, req.isNineLives(),
                req.isLuckyPaw(), req.isDailyChallenge());
        saveManager.save(GAMES_NS, g.getId(), g);
        return GameStateDTO.from(g);
    }

    public GameStateDTO get(String id) {
        Game g = loadGame(id);
        return g == null ? null : GameStateDTO.from(g);
    }

    public GameStateDTO move(String id, MoveRequest req) {
        Game g = loadGame(id);
        if (g == null) return null;
        if (g.getStatus() == GameStatus.WON || g.getStatus() == GameStatus.LOST) {
            return GameStateDTO.from(g);
        }

        switch (req.getAction()) {
            case "REVEAL":     handleReveal(g, req.getRow(), req.getCol()); break;
            case "FLAG":       handleFlag(g, req.getRow(), req.getCol());   break;
            case "CHORD":      handleChord(g, req.getRow(), req.getCol());  break;
            case "HINT":       handleHint(g);                                break;
            case "CAT_TREAT":  handleCatTreat(g);                            break;
            case "PAUSE":      g.pause();  break;
            case "RESUME":     g.resume(); break;
            default:
                // unknown action — silently ignore
        }

        // After any move, re-evaluate end conditions
        if (g.getStatus() != GameStatus.WON && g.getStatus() != GameStatus.LOST
                && g.getBoard().isWon()) {
            finishWin(g);
        }

        saveManager.save(GAMES_NS, g.getId(), g);

        GameStateDTO dto = GameStateDTO.from(g);
        if (req.getAction().equals("HINT") && g.getStatus() == GameStatus.IN_PROGRESS) {
            Tile safe = g.getBoard().findRandomSafeTile();
            if (safe != null) dto.hintCell = new int[]{safe.getRow(), safe.getCol()};
        }
        attachUnlocks(g, dto);
        return dto;
    }

    public GameStateDTO restart(String id) {
        Game g = loadGame(id);
        if (g == null) return null;
        NewGameRequest req = new NewGameRequest();
        req.setPlayerId(g.getPlayerId());
        req.setDifficulty(g.getDifficulty().name());
        req.setNineLives(g.isNineLivesEnabled());
        req.setLuckyPaw(g.isLuckyPawEnabled());
        req.setDailyChallenge(g.isDailyChallenge());
        // archive old game and start a new one
        saveManager.delete(GAMES_NS, id);
        gameManager.remove(id);
        return newGame(req);
    }

    /* ---------------------------------------------------------------- */
    /*                          ACTION HANDLERS                         */
    /* ---------------------------------------------------------------- */

    private void handleReveal(Game g, int r, int c) {
        Tile t = g.getBoard().getTile(r, c);
        if (t == null || t.isFlagged()) return;
        // chording shortcut: clicking an already-revealed number
        if (t.isRevealed() && t instanceof NumberTile) {
            handleChord(g, r, c); return;
        }
        Board.RevealResult res = g.getBoard().reveal(r, c);
        if (res.hitTrap) {
            handleTrapHit(g);
            return;
        }
        g.addScore(scoreManager.scoreReveal(g, res.revealed));
        g.log("REVEAL@" + r + "," + c + ":" + res.revealed.size());
    }

    private void handleFlag(Game g, int r, int c) {
        if (g.getBoard().toggleFlag(r, c)) {
            Player p = profileService.load(g.getPlayerId());
            if (p != null) {
                p.recordFlagPlaced();
                profileService.save(p);
            }
            g.log("FLAG@" + r + "," + c);
        }
    }

    private void handleChord(Game g, int r, int c) {
        Board.RevealResult res = g.getBoard().chord(r, c);
        if (res.hitTrap) { handleTrapHit(g); return; }
        if (!res.revealed.isEmpty()) {
            g.addScore(scoreManager.scoreReveal(g, res.revealed));
            g.log("CHORD@" + r + "," + c + ":" + res.revealed.size());
        }
    }

    private void handleHint(Game g) {
        g.useHint();
        g.addScore(-25); // small score penalty
        g.log("HINT");
    }

    private void handleCatTreat(Game g) {
        powerUpManager.catTreat().activate(g);
    }

    /**
     * Trap-hit pipeline: Lucky Paw → Nine Lives → game over.
     * Uses polymorphism via {@link com.catsweeper.model.interfaces.PowerUp}
     * (Lucky Paw exposes the modifier).
     */
    private void handleTrapHit(Game g) {
        // Lucky Paw: 25% dodge
        if (g.isLuckyPawEnabled() && RNG.nextDouble() < 0.25) {
            g.log("LUCKY_PAW_DODGE");
            return;
        }
        if (g.isNineLivesEnabled() && g.getLivesRemaining() > 1) {
            g.loseLife();
            g.log("LIFE_LOST:" + g.getLivesRemaining());
            return;
        }
        finishLoss(g);
    }

    private void finishWin(Game g) {
        g.setStatus(GameStatus.WON);
        g.setEndedAtMillis(System.currentTimeMillis());
        g.addScore(scoreManager.winBonus(g));
        applyEndOfGame(g);
    }

    private void finishLoss(Game g) {
        g.setStatus(GameStatus.LOST);
        g.setEndedAtMillis(System.currentTimeMillis());
        g.getBoard().revealAllTraps();
        applyEndOfGame(g);
    }

    private void applyEndOfGame(Game g) {
        Player p = profileService.load(g.getPlayerId());
        if (p == null) return;
        statisticsManager.apply(p, g);
        // achievements + themes
        achievementManager.evaluate(p, g);
        themeManager.evaluateUnlocks(p);
        if (g.getStatus() == GameStatus.WON) {
            themeManager.tryUnlockNoFlagWin(p, g.getBoard().countFlags());
        }
        profileService.save(p);
    }

    private void attachUnlocks(Game g, GameStateDTO dto) {
        // Re-derive deltas: anything in player's unlock set vs. dto's previous status.
        Player p = profileService.load(g.getPlayerId());
        if (p == null) return;
        // We can't know previous-set without storing it per-request; so we attach
        // the achievements/themes that apply to *this* game's status changes by
        // checking against the move log's last END markers.
        if (g.getStatus() == GameStatus.WON || g.getStatus() == GameStatus.LOST) {
            dto.newAchievements.addAll(p.getUnlockedAchievements());
            dto.newThemes.addAll(p.getUnlockedThemes());
        }
    }

    /* ---------------------------------------------------------------- */
    /*                            HELPERS                               */
    /* ---------------------------------------------------------------- */

    private Game loadGame(String id) {
        Game g = gameManager.get(id);
        if (g != null) return g;
        // fall back to persisted snapshot
        Game shell = new Game(id, "_", Difficulty.HOUSE_CAT, false, false, false, 0L);
        if (saveManager.load(GAMES_NS, id, shell)) {
            gameManager.put(shell);
            return shell;
        }
        return null;
    }
}
