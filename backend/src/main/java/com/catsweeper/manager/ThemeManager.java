package com.catsweeper.manager;

import com.catsweeper.model.Difficulty;
import com.catsweeper.model.Player;
import org.springframework.stereotype.Component;

import java.util.*;

/**
 * Manages cat-skin themes, their availability, and unlock rules.
 * Each theme has a predicate-driven unlock condition keyed off the player's
 * stats, evaluated after every game.
 */
@Component
public class ThemeManager {

    public static class Theme {
        public final String id;
        public final String displayName;
        public final String accentColor;
        public final String unlockHint;
        public Theme(String id, String displayName, String accent, String hint) {
            this.id = id; this.displayName = displayName;
            this.accentColor = accent; this.unlockHint = hint;
        }
    }

    private final Map<String, Theme> themes = new LinkedHashMap<>();

    public ThemeManager() {
        themes.put("ORANGE_CAT", new Theme("ORANGE_CAT", "Orange Tabby",
                "#e08c5b", "Available from start"));
        themes.put("BLACK_CAT",  new Theme("BLACK_CAT",  "Midnight Black",
                "#3b3742", "Win 3 House Cat games"));
        themes.put("WHITE_CAT",  new Theme("WHITE_CAT",  "Snow White",
                "#e8dfd1", "Win without using flags"));
        themes.put("CALICO",     new Theme("CALICO",     "Calico Patches",
                "#c97f5d", "Win 5 Tiger games"));
        themes.put("SIAMESE",    new Theme("SIAMESE",    "Siamese Royal",
                "#b88a6a", "Reach a 5-game win streak"));
        themes.put("ROYAL_PERSIAN", new Theme("ROYAL_PERSIAN", "Royal Persian",
                "#9b6b9e", "Win Chaos Cat mode"));
    }

    public Collection<Theme> all() { return themes.values(); }
    public Theme get(String id) { return themes.get(id); }

    /** Returns IDs of themes newly unlocked by the given player. */
    public List<String> evaluateUnlocks(Player p) {
        List<String> newly = new ArrayList<>();
        Map<String, Integer> w = p.getWinsByDifficulty();
        if (!p.getUnlockedThemes().contains("BLACK_CAT")
                && w.getOrDefault(Difficulty.HOUSE_CAT.name(), 0) >= 3) {
            p.unlockTheme("BLACK_CAT"); newly.add("BLACK_CAT");
        }
        if (!p.getUnlockedThemes().contains("CALICO")
                && w.getOrDefault(Difficulty.TIGER.name(), 0) >= 5) {
            p.unlockTheme("CALICO"); newly.add("CALICO");
        }
        if (!p.getUnlockedThemes().contains("SIAMESE")
                && p.getBestStreak() >= 5) {
            p.unlockTheme("SIAMESE"); newly.add("SIAMESE");
        }
        if (!p.getUnlockedThemes().contains("ROYAL_PERSIAN")
                && w.getOrDefault(Difficulty.CHAOS_CAT.name(), 0) >= 1) {
            p.unlockTheme("ROYAL_PERSIAN"); newly.add("ROYAL_PERSIAN");
        }
        return newly;
    }

    /** Awarded explicitly when the win was no-flag — service calls this. */
    public boolean tryUnlockNoFlagWin(Player p, int flagsUsed) {
        if (flagsUsed == 0 && !p.getUnlockedThemes().contains("WHITE_CAT")) {
            p.unlockTheme("WHITE_CAT");
            return true;
        }
        return false;
    }
}
