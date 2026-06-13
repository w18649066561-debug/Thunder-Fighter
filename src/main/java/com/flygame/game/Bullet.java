package com.flygame.game;

import com.flygame.util.AssetLoader;

import java.awt.Color;

public class Bullet extends GameObject {
    public Bullet(int x, int y) {
        this.x = x;
        this.y = y;
        this.width = 14;
        this.height = 32;
        this.image = AssetLoader.load("/assets/bullet.png", width, height, new Color(255, 216, 64), "B");
    }

    @Override
    public void move() {
        y -= 13;
    }
}
