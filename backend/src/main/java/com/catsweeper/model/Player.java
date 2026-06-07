package com.catsweeper.model;

import com.catsweeper.model.interfaces.Savable;

import java.util.*;

/**
 * Player profile + persisted stats. Encapsulation: all stat fields are
 * private; the few mutating helpers ({@link #recordWin}, {@link #recordLoss})
 * funnel updates so derived metrics (streaks, best time) stay consistent.
 */
public class Player implements Savable {

    private String id;
    private String name;
    private String activeTheme;
    private final Set<String> unlockedThemes = new LinkedHashSet<>();
    private final Set<String> unlockedAchievements = new LinkedHashSet<>();

    private int wins;
    private int losses;
    private int currentStreak;
    private int bestStreak;
    private long bestTimeSeconds;          // lower is better; 0 = unset
    private long totalPlayTimeSeconds;
    private int totalTilesRevealed;
    private int totalFlagsPlaced;
    private String favoriteDifficulty;
    private final Map<String, Integer> winsByDifficulty = new HashMap<>();

    public Player(String id, String name) {
        this.id = id;
        this.name = name;
        this.activeTheme = "ORANGE_CAT";
        this.unlockedThemes.add("ORANGE_CAT");
        this.bestTimeSeconds = 0;
    }

    /* ------------ Getters / setters ------------ */
    public String getId() { return id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getActiveTheme() { return activeTheme; }
    public void setActiveTheme(String t) {
        if (unlockedThemes.contains(t)) activeTheme = t;
    }
    public Set<String> getUnlockedThemes() { return unlockedThemes; }
    public Set<String> getUnlockedAchievements() { return unlockedAchievements; }

    public int getWins() { return wins; }
    public int getLosses() { return losses; }
    public int getCurrentStreak() { return currentStreak; }
    public int getBestStreak() { return bestStreak; }
    public long getBestTimeSeconds() { return bestTimeSeconds; }
    public long getTotalPlayTimeSeconds() { return totalPlayTimeSeconds; }
    public int getTotalTilesRevealed() { return totalTilesRevealed; }
    public int getTotalFlagsPlaced() { return totalFlagsPlaced; }
    public String getFavoriteDifficulty() { return favoriteDifficulty; }
    public Map<String, Integer> getWinsByDifficulty() { return winsByDifficulty; }
    public int getTotalGames() { return wins + losses; }

    public double getWinRate() {
        int total = getTotalGames();
        return total == 0 ? 0.0 : (wins * 100.0) / total;
    }

    public long getAverageTimeSeconds() {
        return wins == 0 ? 0 : totalPlayTimeSeconds / Math.max(wins, 1);
    }

    /* ------------ Mutators ------------ */
    public void unlockTheme(String theme)   { unlockedThemes.add(theme); }
    public void unlockAchievement(String a) { unlockedAchievements.add(a); }

    public void recordWin(Difficulty d, long seconds) {
        wins++;
        currentStreak++;
        bestStreak = Math.max(bestStreak, currentStreak);
        totalPlayTimeSeconds += seconds;
        if (bestTimeSeconds == 0 || seconds < bestTimeSeconds) bestTimeSeconds = seconds;
        winsByDifficulty.merge(d.name(), 1, Integer::sum);
        recomputeFavorite();
    }

    public void recordLoss(Difficulty d, long seconds) {
        losses++;
        currentStreak = 0;
        totalPlayTimeSeconds += seconds;
    }

    public void recordTilesRevealed(int n) { totalTilesRevealed += n; }
    public void recordFlagPlaced()         { totalFlagsPlaced++; }

    private void recomputeFavorite() {
        favoriteDifficulty = winsByDifficulty.entrySet().stream()
                .max(Map.Entry.comparingByValue())
                .map(Map.Entry::getKey)
                .orElse(null);
    }

    /* ------------ Savable ------------ */
    @Override
    public Map<String, Object> toSnapshot() {
        Map<String, Object> s = new LinkedHashMap<>();
        s.put("id", id);
        s.put("name", name);
        s.put("activeTheme", activeTheme);
        s.put("unlockedThemes", new ArrayList<>(unlockedThemes));
        s.put("unlockedAchievements", new ArrayList<>(unlockedAchievements));
        s.put("wins", wins);
        s.put("losses", losses);
        s.put("currentStreak", currentStreak);
        s.put("bestStreak", bestStreak);
        s.put("bestTimeSeconds", bestTimeSeconds);
        s.put("totalPlayTimeSeconds", totalPlayTimeSeconds);
        s.put("totalTilesRevealed", totalTilesRevealed);
        s.put("totalFlagsPlaced", totalFlagsPlaced);
        s.put("favoriteDifficulty", favoriteDifficulty);
        s.put("winsByDifficulty", winsByDifficulty);
        return s;
    }

    @Override
    @SuppressWarnings("unchecked")
    public void fromSnapshot(Map<String, Object> s) {
        if (s.containsKey("name")) name = (String) s.get("name");
        if (s.containsKey("activeTheme")) activeTheme = (String) s.get("activeTheme");
        if (s.get("unlockedThemes") instanceof Collection) {
            unlockedThemes.clear();
            unlockedThemes.addAll((Collection<String>) s.get("unlockedThemes"));
        }
        if (s.get("unlockedAchievements") instanceof Collection) {
            unlockedAchievements.clear();
            unlockedAchievements.addAll((Collection<String>) s.get("unlockedAchievements"));
        }
        wins = ((Number) s.getOrDefault("wins", 0)).intValue();
        losses = ((Number) s.getOrDefault("losses", 0)).intValue();
        currentStreak = ((Number) s.getOrDefault("currentStreak", 0)).intValue();
        bestStreak = ((Number) s.getOrDefault("bestStreak", 0)).intValue();
        bestTimeSeconds = ((Number) s.getOrDefault("bestTimeSeconds", 0)).longValue();
        totalPlayTimeSeconds = ((Number) s.getOrDefault("totalPlayTimeSeconds", 0)).longValue();
        totalTilesRevealed = ((Number) s.getOrDefault("totalTilesRevealed", 0)).intValue();
        totalFlagsPlaced = ((Number) s.getOrDefault("totalFlagsPlaced", 0)).intValue();
        favoriteDifficulty = (String) s.get("favoriteDifficulty");
    }
}
