package com.flygame.game;

import com.flygame.util.AssetLoader;

import java.awt.Color;
import java.util.Random;

public class Enemy extends GameObject {
    private static final Random RANDOM = new Random();
    private final int speed;

    public Enemy(int panelWidth, int level) {
        this.width = 78;
        this.height = 62;
        int maxX = Math.max(width + 1, panelWidth - width);
        this.x = RANDOM.nextInt(maxX);
        this.y = -height;
        this.speed = 1 + RANDOM.nextInt(3) + Math.min(level, 5);
        this.image = AssetLoader.load("/assets/enemy.png", width, height, new Color(218, 72, 72), "ENEMY");
    }

    @Override
    public void move() {
        y += speed;
    }
}
