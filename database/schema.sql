-- Catsweeper reference schema.
-- The shipped backend uses an in-memory store (InMemoryStore.java) for ease
-- of running. To migrate to a relational database, drop in this schema and
-- swap InMemoryStore for a Spring Data JPA implementation behind SaveManager.
-- Compatible with PostgreSQL, MySQL, and SQLite (with minor tweaks).

CREATE TABLE IF NOT EXISTS players (
    id                       VARCHAR(64) PRIMARY KEY,
    name                     VARCHAR(80) NOT NULL,
    active_theme             VARCHAR(40) NOT NULL DEFAULT 'ORANGE_CAT',
    wins                     INTEGER NOT NULL DEFAULT 0,
    losses                   INTEGER NOT NULL DEFAULT 0,
    current_streak           INTEGER NOT NULL DEFAULT 0,
    best_streak              INTEGER NOT NULL DEFAULT 0,
    best_time_seconds        BIGINT  NOT NULL DEFAULT 0,
    total_play_time_seconds  BIGINT  NOT NULL DEFAULT 0,
    total_tiles_revealed     INTEGER NOT NULL DEFAULT 0,
    total_flags_placed       INTEGER NOT NULL DEFAULT 0,
    favorite_difficulty      VARCHAR(20),
    created_at               TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS player_unlocked_themes (
    player_id VARCHAR(64) NOT NULL REFERENCES players(id) ON DELETE CASCADE,
    theme_id  VARCHAR(40) NOT NULL,
    PRIMARY KEY (player_id, theme_id)
);

CREATE TABLE IF NOT EXISTS player_unlocked_achievements (
    player_id      VARCHAR(64) NOT NULL REFERENCES players(id) ON DELETE CASCADE,
    achievement_id VARCHAR(40) NOT NULL,
    unlocked_at    TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (player_id, achievement_id)
);

CREATE TABLE IF NOT EXISTS player_wins_by_difficulty (
    player_id  VARCHAR(64) NOT NULL REFERENCES players(id) ON DELETE CASCADE,
    difficulty VARCHAR(20) NOT NULL,
    wins       INTEGER NOT NULL DEFAULT 0,
    PRIMARY KEY (player_id, difficulty)
);

CREATE TABLE IF NOT EXISTS games (
    id              VARCHAR(64) PRIMARY KEY,
    player_id       VARCHAR(64) NOT NULL REFERENCES players(id) ON DELETE CASCADE,
    difficulty      VARCHAR(20) NOT NULL,
    status          VARCHAR(20) NOT NULL,
    score           INTEGER NOT NULL DEFAULT 0,
    nine_lives      BOOLEAN NOT NULL DEFAULT FALSE,
    lucky_paw       BOOLEAN NOT NULL DEFAULT FALSE,
    daily_challenge BOOLEAN NOT NULL DEFAULT FALSE,
    seed            BIGINT,
    started_at      BIGINT NOT NULL,
    ended_at        BIGINT,
    -- The full board snapshot lives in JSON for speed; tiles is canonical.
    snapshot_json   TEXT NOT NULL
);

CREATE INDEX IF NOT EXISTS idx_games_player        ON games(player_id);
CREATE INDEX IF NOT EXISTS idx_games_status        ON games(status);
CREATE INDEX IF NOT EXISTS idx_games_difficulty    ON games(difficulty);

-- Optional leaderboard view (top scores per difficulty, last 30 days).
-- Kept as a view so adding it later doesn't require code changes.
-- CREATE VIEW leaderboard AS
-- SELECT player_id, difficulty, MAX(score) AS best_score
-- FROM games
-- WHERE status = 'WON'
-- GROUP BY player_id, difficulty;
