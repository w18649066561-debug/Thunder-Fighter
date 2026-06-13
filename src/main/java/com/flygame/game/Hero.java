package com.flygame.game;

import com.flygame.util.AssetLoader;

import java.awt.Color;

public class Hero extends GameObject {
    private final int speed = 8;
    private boolean up;
    private boolean down;
    private boolean left;
    private boolean right;

    public Hero(int x, int y) {
        this.x = x;
        this.y = y;
        this.width = 92;
        this.height = 92;
        this.image = AssetLoader.load("/assets/hero.png", width, height, new Color(42, 126, 255), "HERO");
    }

    @Override
    public void move() {
    }

    public void update(int panelWidth, int panelHeight) {
        if (up) {
            y = Math.max(0, y - speed);
        }
        if (down) {
            y = Math.min(Math.max(0, panelHeight - height), y + speed);
        }
        if (left) {
            x = Math.max(0, x - speed);
        }
        if (right) {
            x = Math.min(Math.max(0, panelWidth - width), x + speed);
        }
    }

    public Bullet shoot() {
        return new Bullet(x + width / 2 - 7, y - 24);
    }

    public void setUp(boolean up) {
        this.up = up;
    }

    public void setDown(boolean down) {
        this.down = down;
    }

    public void setLeft(boolean left) {
        this.left = left;
    }

    public void setRight(boolean right) {
        this.right = right;
    }

    public void clearMovement() {
        up = false;
        down = false;
        left = false;
        right = false;
    }
}
