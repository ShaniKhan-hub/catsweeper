package com.catsweeper.manager;

import com.catsweeper.model.Difficulty;
import com.catsweeper.model.Game;
import com.catsweeper.model.GameStatus;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * In-memory registry of live games keyed by id. Provides factory methods so
 * controllers/services don't construct {@link Game} directly — keeping
 * lifecycle decisions in one spot.
 */
@Component
public class GameManager {

    private final Map<String, Game> games = new ConcurrentHashMap<>();

    public Game createGame(String playerId, Difficulty d, boolean nineLives,
                           boolean luckyPaw, boolean dailyChallenge) {
        Long seed = dailyChallenge ? dailySeed() : null;
        String id = UUID.randomUUID().toString();
        Game g = new Game(id, playerId, d, nineLives, luckyPaw, dailyChallenge, seed);
        g.setStatus(GameStatus.IN_PROGRESS);
        games.put(id, g);
        return g;
    }

    public Game get(String id) { return games.get(id); }

    public void remove(String id) { games.remove(id); }

    public void put(Game g) { games.put(g.getId(), g); }

    /** Same seed for every player on a given day. */
    private long dailySeed() {
        return LocalDate.now().toEpochDay();
    }
}
