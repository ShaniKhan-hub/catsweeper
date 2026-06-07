package com.catsweeper.model;

import com.catsweeper.model.interfaces.Savable;

import java.util.*;

/**
 * Aggregate root for a single play session. Owns the {@link Board},
 * tracks status, score, timer, and player-affecting modifiers
 * (Nine Lives, Lucky Paw, score bonuses).
 */
public class Game implements Savable {

    private final String id;
    private final String playerId;
    private final Difficulty difficulty;
    private final Board board;
    private GameStatus status;

    private long startedAtMillis;
    private long endedAtMillis;
    private long pausedAccumulatedMillis;
    private long lastPauseStartedMillis;

    private int score;
    private int comboChainCount;
    private int livesRemaining;       // 1 in normal mode, 3 in Nine Lives
    private boolean nineLivesEnabled;
    private boolean luckyPawEnabled;
    private int hintsUsed;
    private int catTreatsUsed;
    private boolean dailyChallenge;
    private final List<String> moveLog = new ArrayList<>();

    public Game(String id, String playerId, Difficulty difficulty,
                boolean nineLives, boolean luckyPaw,
                boolean dailyChallenge, Long seed) {
        this.id = id;
        this.playerId = playerId;
        this.difficulty = difficulty;
        this.board = new Board(difficulty.getRows(), difficulty.getCols(),
                difficulty.getTraps(), seed);
        this.status = GameStatus.NOT_STARTED;
        this.nineLivesEnabled = nineLives;
        this.luckyPawEnabled = luckyPaw;
        this.dailyChallenge = dailyChallenge;
        this.livesRemaining = nineLives ? 3 : 1;
        this.startedAtMillis = System.currentTimeMillis();
    }

    /* ------------ Accessors ------------ */
    public String     getId()         { return id; }
    public String     getPlayerId()   { return playerId; }
    public Difficulty getDifficulty() { return difficulty; }
    public Board      getBoard()      { return board; }
    public GameStatus getStatus()     { return status; }
    public int        getScore()      { return score; }
    public int        getComboChainCount() { return comboChainCount; }
    public int        getLivesRemaining()  { return livesRemaining; }
    public boolean    isNineLivesEnabled() { return nineLivesEnabled; }
    public boolean    isLuckyPawEnabled()  { return luckyPawEnabled; }
    public int        getHintsUsed()       { return hintsUsed; }
    public int        getCatTreatsUsed()   { return catTreatsUsed; }
    public boolean    isDailyChallenge()   { return dailyChallenge; }
    public List<String> getMoveLog()       { return moveLog; }

    public void setStatus(GameStatus s) { this.status = s; }
    public void addScore(int n) { this.score += n; }

    public void incrementCombo()  { this.comboChainCount++; }
    public void resetCombo()      { this.comboChainCount = 0; }
    public void useHint()         { this.hintsUsed++; }
    public void useCatTreat()     { this.catTreatsUsed++; }
    public void loseLife()        { this.livesRemaining = Math.max(0, livesRemaining - 1); }
    public void log(String entry) { moveLog.add(entry); }

    public long getStartedAtMillis()       { return startedAtMillis; }
    public long getEndedAtMillis()         { return endedAtMillis; }
    public void setEndedAtMillis(long t)   { this.endedAtMillis = t; }
    public long getPausedAccumulatedMillis() { return pausedAccumulatedMillis; }

    /** Effective elapsed seconds excluding paused time. */
    public long getElapsedSeconds() {
        long now = (status == GameStatus.WON || status == GameStatus.LOST)
                   ? endedAtMillis : System.currentTimeMillis();
        long pausedExtra = (status == GameStatus.PAUSED)
                           ? now - lastPauseStartedMillis : 0;
        long active = now - startedAtMillis - pausedAccumulatedMillis - pausedExtra;
        return Math.max(0, active / 1000);
    }

    public void pause() {
        if (status != GameStatus.IN_PROGRESS) return;
        status = GameStatus.PAUSED;
        lastPauseStartedMillis = System.currentTimeMillis();
    }

    public void resume() {
        if (status != GameStatus.PAUSED) return;
        pausedAccumulatedMillis += System.currentTimeMillis() - lastPauseStartedMillis;
        status = GameStatus.IN_PROGRESS;
    }

    /* ------------ Savable ------------ */
    @Override
    public Map<String, Object> toSnapshot() {
        Map<String, Object> s = new LinkedHashMap<>();
        s.put("id", id);
        s.put("playerId", playerId);
        s.put("difficulty", difficulty.name());
        s.put("status", status.name());
        s.put("score", score);
        s.put("livesRemaining", livesRemaining);
        s.put("nineLivesEnabled", nineLivesEnabled);
        s.put("luckyPawEnabled", luckyPawEnabled);
        s.put("dailyChallenge", dailyChallenge);
        s.put("startedAtMillis", startedAtMillis);
        s.put("pausedAccumulatedMillis", pausedAccumulatedMillis);
        s.put("hintsUsed", hintsUsed);
        s.put("catTreatsUsed", catTreatsUsed);
        s.put("comboChainCount", comboChainCount);
        s.put("board", board.toSnapshot());
        return s;
    }

    @Override
    @SuppressWarnings("unchecked")
    public void fromSnapshot(Map<String, Object> s) {
        status = GameStatus.valueOf((String) s.getOrDefault("status", "NOT_STARTED"));
        score = ((Number) s.getOrDefault("score", 0)).intValue();
        livesRemaining = ((Number) s.getOrDefault("livesRemaining", 1)).intValue();
        nineLivesEnabled = (boolean) s.getOrDefault("nineLivesEnabled", false);
        luckyPawEnabled = (boolean) s.getOrDefault("luckyPawEnabled", false);
        dailyChallenge = (boolean) s.getOrDefault("dailyChallenge", false);
        startedAtMillis = ((Number) s.getOrDefault("startedAtMillis",
                System.currentTimeMillis())).longValue();
        pausedAccumulatedMillis = ((Number)
                s.getOrDefault("pausedAccumulatedMillis", 0)).longValue();
        hintsUsed = ((Number) s.getOrDefault("hintsUsed", 0)).intValue();
        catTreatsUsed = ((Number) s.getOrDefault("catTreatsUsed", 0)).intValue();
        comboChainCount = ((Number) s.getOrDefault("comboChainCount", 0)).intValue();
        if (s.get("board") instanceof Map) {
            board.fromSnapshot((Map<String, Object>) s.get("board"));
        }
    }
}
