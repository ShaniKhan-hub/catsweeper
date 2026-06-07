package com.catsweeper.service;

import com.catsweeper.dto.StatsDTO;
import com.catsweeper.manager.AchievementManager;
import com.catsweeper.manager.ThemeManager;
import com.catsweeper.model.Player;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.LinkedHashMap;
import java.util.Map;

@Service
public class StatsService {

    private final ProfileService profileService;
    private final AchievementManager achievementManager;
    private final ThemeManager themeManager;

    @Autowired
    public StatsService(ProfileService profileService,
                        AchievementManager achievementManager,
                        ThemeManager themeManager) {
        this.profileService = profileService;
        this.achievementManager = achievementManager;
        this.themeManager = themeManager;
    }

    public StatsDTO statsFor(String playerId) {
        Player p = profileService.load(playerId);
        if (p == null) return null;
        return StatsDTO.from(p);
    }

    public Map<String, Object> achievementsFor(String playerId) {
        Player p = profileService.getOrCreate(playerId, null);
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("unlocked", p.getUnlockedAchievements());
        out.put("catalog", achievementManager.all());
        return out;
    }

    public Map<String, Object> themesFor(String playerId) {
        Player p = profileService.getOrCreate(playerId, null);
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("active", p.getActiveTheme());
        out.put("unlocked", p.getUnlockedThemes());
        out.put("catalog", themeManager.all());
        return out;
    }
}
