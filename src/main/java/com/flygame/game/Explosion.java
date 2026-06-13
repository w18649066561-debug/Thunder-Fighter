package com.flygame.game;

import com.flygame.util.AssetLoader;

import java.awt.Color;
import java.awt.Graphics;
import java.awt.Image;

public class Explosion {
    private static final int SIZE = 82;
    private static final Image[] FRAMES = new Image[5];

    static {
        for (int i = 0; i < FRAMES.length; i++) {
            FRAMES[i] = AssetLoader.load("/assets/blast" + (i + 1) + ".png", SIZE, SIZE, new Color(255, 112, 46), "BOOM");
        }
    }

    private final int x;
    private final int y;
    private int tick;
    private int frameIndex;
    private boolean finished;

    public Explosion(int x, int y) {
        this.x = x;
        this.y = y;
    }

    public void update() {
        tick++;
        if (tick % 7 == 0) {
            frameIndex++;
            finished = frameIndex >= FRAMES.length;
        }
    }

    public void draw(Graphics g) {
        if (!finished && frameIndex < FRAMES.length) {
            g.drawImage(FRAMES[frameIndex], x, y, null);
        }
    }

    public boolean isFinished() {
        return finished;
    }
}
