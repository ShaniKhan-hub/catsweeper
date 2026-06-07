package com.catsweeper.model.interfaces;

/**
 * Implemented by anything that contributes to the player's score.
 * Allows {@code ScoreManager} to treat tiles, combos, and power-ups uniformly.
 */
public interface Scorable {
    int getScoreValue();
}
