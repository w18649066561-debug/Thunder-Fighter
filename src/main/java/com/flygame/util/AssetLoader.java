package com.flygame.util;

import javax.imageio.ImageIO;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.net.URL;

public final class AssetLoader {
    private AssetLoader() {
    }

    public static Image load(String resourcePath, int width, int height, Color fallbackColor, String fallbackText) {
        BufferedImage image = read(resourcePath);
        if (image == null) {
            image = fallback(width, height, fallbackColor, fallbackText);
        }
        return image.getScaledInstance(width, height, Image.SCALE_SMOOTH);
    }

    public static Image loadOriginal(String resourcePath, int width, int height, Color fallbackColor, String fallbackText) {
        BufferedImage image = read(resourcePath);
        return image == null ? fallback(width, height, fallbackColor, fallbackText) : image;
    }

    private static BufferedImage read(String resourcePath) {
        URL resource = AssetLoader.class.getResource(resourcePath);
        if (resource == null) {
            System.err.println("资源不存在: " + resourcePath);
            return null;
        }
        try {
            return ImageIO.read(resource);
        } catch (IOException ex) {
            System.err.println("资源读取失败: " + resourcePath + " - " + ex.getMessage());
            return null;
        }
    }

    private static BufferedImage fallback(int width, int height, Color color, String text) {
        BufferedImage image = new BufferedImage(Math.max(width, 1), Math.max(height, 1), BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = image.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setColor(color);
        g.fillRoundRect(0, 0, image.getWidth(), image.getHeight(), 10, 10);
        g.setColor(Color.WHITE);
        g.setFont(new Font("Dialog", Font.BOLD, Math.max(12, image.getHeight() / 5)));
        int textWidth = g.getFontMetrics().stringWidth(text);
        g.drawString(text, Math.max(4, (image.getWidth() - textWidth) / 2), image.getHeight() / 2);
        g.dispose();
        return image;
    }
}
