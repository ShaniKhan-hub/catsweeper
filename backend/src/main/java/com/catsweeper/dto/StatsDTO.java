package com.catsweeper.dto;

import com.catsweeper.model.Player;

import java.util.HashMap;
import java.util.Map;

public class StatsDTO {
    public int wins;
    public int losses;
    public int totalGames;
    public double winRate;
    public int currentStreak;
    public int bestStreak;
    public long bestTimeSeconds;
    public long averageTimeSeconds;
    public int totalTilesRevealed;
    public int totalFlagsPlaced;
    public String favoriteDifficulty;
    public Map<String, Integer> winsByDifficulty;

    public static StatsDTO from(Player p) {
        StatsDTO s = new StatsDTO();
        s.wins = p.getWins();
        s.losses = p.getLosses();
        s.totalGames = p.getTotalGames();
        s.winRate = Math.round(p.getWinRate() * 10.0) / 10.0;
        s.currentStreak = p.getCurrentStreak();
        s.bestStreak = p.getBestStreak();
        s.bestTimeSeconds = p.getBestTimeSeconds();
        s.averageTimeSeconds = p.getAverageTimeSeconds();
        s.totalTilesRevealed = p.getTotalTilesRevealed();
        s.totalFlagsPlaced = p.getTotalFlagsPlaced();
        s.favoriteDifficulty = p.getFavoriteDifficulty();
        s.winsByDifficulty = new HashMap<>(p.getWinsByDifficulty());
        return s;
    }
}
