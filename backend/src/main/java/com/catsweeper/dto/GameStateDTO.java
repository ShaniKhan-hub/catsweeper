package com.catsweeper.dto;

import com.catsweeper.model.*;

import java.util.ArrayList;
import java.util.List;

/** Compact, JSON-friendly view of the game for the frontend. */
public class GameStateDTO {
    public String id;
    public String difficulty;
    public String status;
    public int rows;
    public int cols;
    public int trapCount;
    public int flagsPlaced;
    public int score;
    public int comboChain;
    public int livesRemaining;
    public boolean nineLives;
    public boolean luckyPaw;
    public boolean daily;
    public int catTreatsUsed;
    public int hintsUsed;
    public long elapsedSeconds;
    public List<TileDTO> tiles = new ArrayList<>();
    public List<String> newAchievements = new ArrayList<>();
    public List<String> newThemes = new ArrayList<>();
    /** ephemeral hint: {row,col} of one safe tile to nudge the player. */
    public int[] hintCell;

    public static class TileDTO {
        public int r, c;
        public String type;     // EMPTY | NUMBER | TRAP | HIDDEN
        public boolean revealed;
        public boolean flagged;
        public Integer n;       // for NUMBER
        public String trapKind; // for TRAP, when revealed
    }

    public static GameStateDTO from(Game g) {
        GameStateDTO dto = new GameStateDTO();
        dto.id = g.getId();
        dto.difficulty = g.getDifficulty().name();
        dto.status = g.getStatus().name();
        Board b = g.getBoard();
        dto.rows = b.getRows();
        dto.cols = b.getCols();
        dto.trapCount = b.getTrapCount();
        dto.flagsPlaced = b.countFlags();
        dto.score = g.getScore();
        dto.comboChain = g.getComboChainCount();
        dto.livesRemaining = g.getLivesRemaining();
        dto.nineLives = g.isNineLivesEnabled();
        dto.luckyPaw = g.isLuckyPawEnabled();
        dto.daily = g.isDailyChallenge();
        dto.catTreatsUsed = g.getCatTreatsUsed();
        dto.hintsUsed = g.getHintsUsed();
        dto.elapsedSeconds = g.getElapsedSeconds();

        boolean ended = g.getStatus() == GameStatus.WON || g.getStatus() == GameStatus.LOST;
        for (int r = 0; r < b.getRows(); r++)
            for (int c = 0; c < b.getCols(); c++) {
                Tile t = b.getTile(r, c);
                TileDTO td = new TileDTO();
                td.r = r; td.c = c;
                td.flagged = t.isFlagged();
                if (t.isRevealed() || ended) {
                    td.revealed = t.isRevealed() || (ended && t.isTrap());
                    td.type = t.getType();
                    if (t instanceof NumberTile) td.n = ((NumberTile) t).getAdjacentTraps();
                    if (t instanceof TrapTile && (t.isRevealed() || ended))
                        td.trapKind = ((TrapTile) t).getKind().name();
                } else {
                    td.revealed = false;
                    td.type = "HIDDEN";
                }
                dto.tiles.add(td);
            }
        return dto;
    }
}
