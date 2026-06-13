package com.flygame.game;

public class GameResult {
    private final int score;
    private final int level;
    private final int playedSeconds;

    public GameResult(int score, int level, int playedSeconds) {
        this.score = score;
        this.level = level;
        this.playedSeconds = playedSeconds;
    }

    public int getScore() {
        return score;
    }

    public int getLevel() {
        return level;
    }

    public int getPlayedSeconds() {
        return playedSeconds;
    }
}
