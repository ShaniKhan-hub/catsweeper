package com.catsweeper.manager;

import com.catsweeper.model.*;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.function.BiPredicate;

/**
 * Catalog of achievements + rules for awarding them. Each rule is a
 * {@link BiPredicate} on (Player, Game) so adding new achievements is a
 * one-line registration — open/closed principle in practice.
 */
@Component
public class AchievementManager {

    private static class Rule {
        final Achievement def;
        final BiPredicate<Player, Game> test;
        Rule(Achievement def, BiPredicate<Player, Game> test) {
            this.def = def; this.test = test;
        }
    }

    private final List<Rule> rules = new ArrayList<>();
    private final Map<String, Achievement> all = new LinkedHashMap<>();

    public AchievementManager() {
        register(new Achievement("FIRST_WIN", "First Whiskers",
                        "Win your very first game.", "🎉"),
                (p, g) -> g.getStatus() == GameStatus.WON && p.getWins() == 1);
        register(new Achievement("SPEED_RUNNER", "Speed Runner",
                        "Win a House Cat game under 60 seconds.", "⚡"),
                (p, g) -> g.getStatus() == GameStatus.WON
                        && g.getDifficulty() == Difficulty.HOUSE_CAT
                        && g.getElapsedSeconds() <= 60);
        register(new Achievement("NO_FLAGS", "Pure Instinct",
                        "Win a game without placing any flags.", "🌟"),
                (p, g) -> g.getStatus() == GameStatus.WON
                        && g.getBoard().countFlags() == 0);
        register(new Achievement("TEN_WINS", "Ten-Time Champ",
                        "Reach 10 total wins.", "🏆"),
                (p, g) -> p.getWins() >= 10);
        register(new Achievement("TIGER_CONQUEROR", "Tiger Conqueror",
                        "Win a Tiger-mode game.", "🐯"),
                (p, g) -> g.getStatus() == GameStatus.WON
                        && g.getDifficulty() == Difficulty.TIGER);
        register(new Achievement("STREAK_5", "Hot Paws",
                        "Hit a 5-game win streak.", "🔥"),
                (p, g) -> p.getCurrentStreak() >= 5);
        register(new Achievement("CHAOS_TAMER", "Chaos Tamer",
                        "Conquer Chaos Cat mode.", "👑"),
                (p, g) -> g.getStatus() == GameStatus.WON
                        && g.getDifficulty() == Difficulty.CHAOS_CAT);
    }

    private void register(Achievement a, BiPredicate<Player, Game> rule) {
        all.put(a.getId(), a);
        rules.add(new Rule(a, rule));
    }

    public Collection<Achievement> all() { return all.values(); }
    public Achievement get(String id)    { return all.get(id); }

    /** Returns achievements newly unlocked by the player after this game. */
    public List<Achievement> evaluate(Player player, Game game) {
        List<Achievement> newly = new ArrayList<>();
        for (Rule r : rules) {
            if (player.getUnlockedAchievements().contains(r.def.getId())) continue;
            if (r.test.test(player, game)) {
                player.unlockAchievement(r.def.getId());
                newly.add(r.def);
            }
        }
        return newly;
    }
}
