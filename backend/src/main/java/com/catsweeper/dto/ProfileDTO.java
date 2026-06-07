package com.catsweeper.dto;

import com.catsweeper.model.Player;

import java.util.*;

public class ProfileDTO {
    public String id;
    public String name;
    public String activeTheme;
    public List<String> unlockedThemes;
    public List<String> unlockedAchievements;

    public static ProfileDTO from(Player p) {
        ProfileDTO d = new ProfileDTO();
        d.id = p.getId();
        d.name = p.getName();
        d.activeTheme = p.getActiveTheme();
        d.unlockedThemes = new ArrayList<>(p.getUnlockedThemes());
        d.unlockedAchievements = new ArrayList<>(p.getUnlockedAchievements());
        return d;
    }
}
