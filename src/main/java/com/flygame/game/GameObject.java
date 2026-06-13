package com.flygame.game;

import java.awt.Graphics;
import java.awt.Image;
import java.awt.Rectangle;

public abstract class GameObject {
    protected int x;
    protected int y;
    protected int width;
    protected int height;
    protected Image image;

    public abstract void move();

    public void draw(Graphics g) {
        if (image != null) {
            g.drawImage(image, x, y, width, height, null);
        }
    }

    public Rectangle bounds() {
        return new Rectangle(x, y, width, height);
    }

    public boolean outOfBounds(int panelWidth, int panelHeight) {
        return x < -width || x > panelWidth || y < -height || y > panelHeight;
    }

    public int getX() {
        return x;
    }

    public int getY() {
        return y;
    }
}
