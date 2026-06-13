package com.flygame.game;

public class GameSnapshot {
    private final GameState state;
    private final int score;
    private final int life;
    private final int level;
    private final int bombs;
    private final int passedEnemies;
    private final int activeEnemies;
    private final int playedSeconds;

    public GameSnapshot(GameState state,
                        int score,
                        int life,
                        int level,
                        int bombs,
                        int passedEnemies,
                        int activeEnemies,
                        int playedSeconds) {
        this.state = state;
        this.score = score;
        this.life = life;
        this.level = level;
        this.bombs = bombs;
        this.passedEnemies = passedEnemies;
        this.activeEnemies = activeEnemies;
        this.playedSeconds = playedSeconds;
    }

    public GameState getState() {
        return state;
    }

    public int getScore() {
        return score;
    }

    public int getLife() {
        return life;
    }

    public int getLevel() {
        return level;
    }

    public int getBombs() {
        return bombs;
    }

    public int getPassedEnemies() {
        return passedEnemies;
    }

    public int getActiveEnemies() {
        return activeEnemies;
    }

    public int getPlayedSeconds() {
        return playedSeconds;
    }
}
