package com.flygame.ui;

import com.flygame.game.Bullet;
import com.flygame.game.Enemy;
import com.flygame.game.Explosion;
import com.flygame.game.GameOverListener;
import com.flygame.game.GameResult;
import com.flygame.game.GameSnapshot;
import com.flygame.game.GameState;
import com.flygame.game.Hero;
import com.flygame.util.AssetLoader;

import javax.swing.AbstractAction;
import javax.swing.ActionMap;
import javax.swing.InputMap;
import javax.swing.JPanel;
import javax.swing.KeyStroke;
import javax.swing.Timer;
import java.awt.AlphaComposite;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.RenderingHints;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;
import java.util.ArrayList;
import java.util.List;

public class GamePanel extends JPanel {
    private final Image background = AssetLoader.loadOriginal("/assets/background.jpg", 900, 900, Color.BLACK, "BG");
    private final List<Bullet> bullets = new ArrayList<Bullet>();
    private final List<Enemy> enemies = new ArrayList<Enemy>();
    private final List<Explosion> explosions = new ArrayList<Explosion>();
    private final Timer timer;

    private InfoPanel infoPanel;
    private GameOverListener gameOverListener;
    private Hero hero;
    private GameState state = GameState.READY;
    private int bgY1;
    private int bgY2 = -900;
    private int enemyCounter;
    private int score;
    private int level = 1;
    private int life = 5;
    private int bombs = 1;
    private int passedEnemies;
    private int runningTicks;
    private int nextBombScore = 15;
    private long lastShotTime;
    private boolean gameOverNotified;

    public GamePanel() {
        setPreferredSize(new Dimension(900, 760));
        setBackground(Color.BLACK);
        setFocusable(true);
        resetGame(false);
        installKeyBindings();
        timer = new Timer(16, e -> {
            updateGame();
            repaint();
        });
        timer.start();
    }

    public void setInfoPanel(InfoPanel infoPanel) {
        this.infoPanel = infoPanel;
        emitSnapshot();
    }

    public void setGameOverListener(GameOverListener gameOverListener) {
        this.gameOverListener = gameOverListener;
    }

    public void startGame() {
        if (state == GameState.GAME_OVER) {
            resetGame(true);
        } else if (state == GameState.READY || state == GameState.PAUSED) {
            state = GameState.RUNNING;
            emitSnapshot();
            requestFocusInWindow();
        }
    }

    public void pauseGame() {
        if (state == GameState.RUNNING) {
            state = GameState.PAUSED;
            hero.clearMovement();
            emitSnapshot();
            repaint();
        }
    }

    public void togglePause() {
        if (state == GameState.RUNNING) {
            pauseGame();
        } else if (state == GameState.PAUSED) {
            startGame();
        }
    }

    public void restartGame() {
        resetGame(true);
        requestFocusInWindow();
    }

    private void resetGame(boolean startImmediately) {
        int panelWidth = getPanelWidth();
        int panelHeight = getPanelHeight();
        hero = new Hero(Math.max(0, panelWidth / 2 - 46), Math.max(0, panelHeight - 130));
        bullets.clear();
        enemies.clear();
        explosions.clear();
        bgY1 = 0;
        bgY2 = -panelHeight;
        enemyCounter = 0;
        score = 0;
        level = 1;
        life = 5;
        bombs = 1;
        passedEnemies = 0;
        runningTicks = 0;
        nextBombScore = 15;
        lastShotTime = 0;
        gameOverNotified = false;
        state = startImmediately ? GameState.RUNNING : GameState.READY;
        emitSnapshot();
        repaint();
    }

    private void installKeyBindings() {
        bind("up-pressed", KeyEvent.VK_W, false, () -> hero.setUp(true));
        bind("up-released", KeyEvent.VK_W, true, () -> hero.setUp(false));
        bind("down-pressed", KeyEvent.VK_S, false, () -> hero.setDown(true));
        bind("down-released", KeyEvent.VK_S, true, () -> hero.setDown(false));
        bind("left-pressed", KeyEvent.VK_A, false, () -> hero.setLeft(true));
        bind("left-released", KeyEvent.VK_A, true, () -> hero.setLeft(false));
        bind("right-pressed", KeyEvent.VK_D, false, () -> hero.setRight(true));
        bind("right-released", KeyEvent.VK_D, true, () -> hero.setRight(false));
        bind("shoot", KeyEvent.VK_J, false, this::shoot);
        bind("bomb", KeyEvent.VK_H, false, this::useBomb);
        bind("pause", KeyEvent.VK_P, false, this::togglePause);
        bind("restart", KeyEvent.VK_R, false, this::restartGame);
        bind("start", KeyEvent.VK_SPACE, false, this::startGame);
    }

    private void bind(String name, int keyCode, boolean onRelease, final Runnable runnable) {
        InputMap inputMap = getInputMap(WHEN_IN_FOCUSED_WINDOW);
        ActionMap actionMap = getActionMap();
        inputMap.put(KeyStroke.getKeyStroke(keyCode, 0, onRelease), name);
        actionMap.put(name, new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                runnable.run();
            }
        });
    }

    private void shoot() {
        if (state != GameState.RUNNING) {
            return;
        }
        long now = System.currentTimeMillis();
        if (now - lastShotTime >= 120) {
            bullets.add(hero.shoot());
            lastShotTime = now;
        }
    }

    private void useBomb() {
        if (state != GameState.RUNNING || bombs <= 0 || enemies.isEmpty()) {
            return;
        }
        for (Enemy enemy : enemies) {
            explosions.add(new Explosion(enemy.getX(), enemy.getY()));
        }
        score += enemies.size();
        enemies.clear();
        bombs--;
        updateLevelAndAwards();
        emitSnapshot();
    }

    private void updateGame() {
        if (state != GameState.RUNNING) {
            return;
        }
        runningTicks++;
        moveBackground();
        hero.update(getPanelWidth(), getPanelHeight());
        spawnEnemies();
        moveEnemies();
        moveBullets();
        handleBulletHits();
        handleHeroHits();
        updateExplosions();
        updateLevelAndAwards();
        emitSnapshot();
    }

    private void moveBackground() {
        int height = getPanelHeight();
        bgY1 += 2;
        bgY2 += 2;
        if (bgY1 >= height) {
            bgY1 = bgY2 - height;
        }
        if (bgY2 >= height) {
            bgY2 = bgY1 - height;
        }
    }

    private void spawnEnemies() {
        enemyCounter++;
        int interval = Math.max(24, 70 - level * 3);
        if (enemyCounter >= interval) {
            enemies.add(new Enemy(getPanelWidth(), level));
            enemyCounter = 0;
        }
    }

    private void moveEnemies() {
        for (int i = 0; i < enemies.size(); i++) {
            Enemy enemy = enemies.get(i);
            enemy.move();
            if (enemy.getY() > getPanelHeight()) {
                enemies.remove(i);
                i--;
                passedEnemies++;
                life--;
                if (life <= 0) {
                    finishGame();
                    return;
                }
            }
        }
    }

    private void moveBullets() {
        for (int i = 0; i < bullets.size(); i++) {
            Bullet bullet = bullets.get(i);
            bullet.move();
            if (bullet.outOfBounds(getPanelWidth(), getPanelHeight())) {
                bullets.remove(i);
                i--;
            }
        }
    }

    private void handleBulletHits() {
        for (int i = 0; i < bullets.size(); i++) {
            Bullet bullet = bullets.get(i);
            boolean hit = false;
            for (int j = 0; j < enemies.size(); j++) {
                Enemy enemy = enemies.get(j);
                if (bullet.bounds().intersects(enemy.bounds())) {
                    explosions.add(new Explosion(enemy.getX(), enemy.getY()));
                    enemies.remove(j);
                    score++;
                    hit = true;
                    break;
                }
            }
            if (hit) {
                bullets.remove(i);
                i--;
            }
        }
    }

    private void handleHeroHits() {
        for (int i = 0; i < enemies.size(); i++) {
            Enemy enemy = enemies.get(i);
            if (hero.bounds().intersects(enemy.bounds())) {
                explosions.add(new Explosion(enemy.getX(), enemy.getY()));
                enemies.remove(i);
                i--;
                life--;
                if (life <= 0) {
                    finishGame();
                    return;
                }
            }
        }
    }

    private void updateExplosions() {
        for (int i = 0; i < explosions.size(); i++) {
            Explosion explosion = explosions.get(i);
            explosion.update();
            if (explosion.isFinished()) {
                explosions.remove(i);
                i--;
            }
        }
    }

    private void updateLevelAndAwards() {
        level = Math.max(1, score / 20 + 1);
        while (score >= nextBombScore) {
            bombs++;
            nextBombScore += 15;
        }
    }

    private void finishGame() {
        state = GameState.GAME_OVER;
        hero.clearMovement();
        life = Math.max(0, life);
        emitSnapshot();
        if (!gameOverNotified && gameOverListener != null) {
            gameOverNotified = true;
            gameOverListener.onGameOver(new GameResult(score, level, playedSeconds()));
        }
    }

    private void emitSnapshot() {
        if (infoPanel != null) {
            infoPanel.update(new GameSnapshot(state, score, Math.max(life, 0), level, bombs,
                    passedEnemies, enemies.size(), playedSeconds()));
        }
    }

    private int playedSeconds() {
        return runningTicks / 60;
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        int width = getPanelWidth();
        int height = getPanelHeight();
        g.drawImage(background, 0, bgY1, width, height, null);
        g.drawImage(background, 0, bgY2, width, height, null);

        for (Explosion explosion : explosions) {
            explosion.draw(g);
        }
        for (Enemy enemy : enemies) {
            enemy.draw(g);
        }
        for (Bullet bullet : bullets) {
            bullet.draw(g);
        }
        hero.draw(g);

        if (state == GameState.READY) {
            drawOverlay(g, "点击开始或按空格开始", "WASD移动  J射击  H核弹  P暂停  R重开");
        } else if (state == GameState.PAUSED) {
            drawOverlay(g, "游戏已暂停", "点击继续或按 P 继续");
        } else if (state == GameState.GAME_OVER) {
            drawOverlay(g, "游戏结束", "点击再来一局或按 R 重新开始");
        }
    }

    private void drawOverlay(Graphics g, String title, String subtitle) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.68f));
        g2.setColor(Color.BLACK);
        g2.fillRect(0, 0, getPanelWidth(), getPanelHeight());
        g2.setComposite(AlphaComposite.SrcOver);
        g2.setColor(Color.WHITE);
        g2.setFont(new Font("宋体", Font.BOLD, 42));
        drawCentered(g2, title, getPanelHeight() / 2 - 18);
        g2.setFont(new Font("微软雅黑", Font.PLAIN, 20));
        drawCentered(g2, subtitle, getPanelHeight() / 2 + 28);
        g2.dispose();
    }

    private void drawCentered(Graphics2D g2, String text, int y) {
        int textWidth = g2.getFontMetrics().stringWidth(text);
        g2.drawString(text, Math.max(16, (getPanelWidth() - textWidth) / 2), y);
    }

    private int getPanelWidth() {
        return getWidth() > 0 ? getWidth() : 900;
    }

    private int getPanelHeight() {
        return getHeight() > 0 ? getHeight() : 760;
    }
}
