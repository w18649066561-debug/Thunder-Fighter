package com.flygame.game;

public enum GameState {
    READY("待开始"),
    RUNNING("游戏中"),
    PAUSED("已暂停"),
    GAME_OVER("游戏结束");

    private final String text;

    GameState(String text) {
        this.text = text;
    }

    public String getText() {
        return text;
    }
}
