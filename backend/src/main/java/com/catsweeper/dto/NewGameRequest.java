package com.catsweeper.dto;

public class NewGameRequest {
    private String playerId;
    private String difficulty;
    private boolean nineLives;
    private boolean luckyPaw;
    private boolean dailyChallenge;

    public String getPlayerId()    { return playerId; }
    public void setPlayerId(String s) { this.playerId = s; }
    public String getDifficulty()  { return difficulty; }
    public void setDifficulty(String s) { this.difficulty = s; }
    public boolean isNineLives()      { return nineLives; }
    public void setNineLives(boolean b) { this.nineLives = b; }
    public boolean isLuckyPaw()       { return luckyPaw; }
    public void setLuckyPaw(boolean b)  { this.luckyPaw = b; }
    public boolean isDailyChallenge() { return dailyChallenge; }
    public void setDailyChallenge(boolean b) { this.dailyChallenge = b; }
}
