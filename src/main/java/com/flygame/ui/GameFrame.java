package com.flygame.ui;

import com.flygame.domain.ScoreBoardEntry;
import com.flygame.domain.UserAccount;
import com.flygame.game.GameOverListener;
import com.flygame.game.GameResult;
import com.flygame.service.AuthService;
import com.flygame.service.ScoreService;
import com.flygame.util.AssetLoader;

import javax.swing.JFrame;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JOptionPane;
import javax.swing.JSplitPane;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class GameFrame extends JFrame {
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private final UserAccount user;
    private final AuthService authService;
    private final ScoreService scoreService;
    private final GamePanel gamePanel;
    private final InfoPanel infoPanel;

    public GameFrame(UserAccount user, AuthService authService, ScoreService scoreService) {
        this.user = user;
        this.authService = authService;
        this.scoreService = scoreService;
        this.gamePanel = new GamePanel();
        this.infoPanel = new InfoPanel(user.getDisplayName());

        setTitle("雷霆战机 - " + user.getDisplayName());
        setIconImage(AssetLoader.load("/assets/hero.png", 64, 64, Color.BLUE, "H"));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1220, 820);
        setLocationRelativeTo(null);
        initMenu();
        initContent();
        bindActions();
    }

    private void initContent() {
        infoPanel.setBestScore(scoreService.bestScore(user));
        gamePanel.setInfoPanel(infoPanel);
        gamePanel.setGameOverListener(new GameOverListener() {
            @Override
            public void onGameOver(GameResult result) {
                scoreService.saveScore(user, result.getScore(), result.getLevel(), result.getPlayedSeconds());
                infoPanel.setBestScore(scoreService.bestScore(user));
                JOptionPane.showMessageDialog(GameFrame.this,
                        "本局得分: " + result.getScore() + "\n达到关卡: " + result.getLevel(),
                        "游戏结束",
                        JOptionPane.INFORMATION_MESSAGE);
            }
        });

        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, gamePanel, infoPanel);
        splitPane.setResizeWeight(1.0);
        splitPane.setDividerSize(4);
        splitPane.setContinuousLayout(true);
        add(splitPane, BorderLayout.CENTER);
    }

    private void initMenu() {
        Font font = new Font("微软雅黑", Font.BOLD, 15);
        JMenuBar menuBar = new JMenuBar();

        JMenu gameMenu = new JMenu("游戏");
        gameMenu.setFont(font);
        gameMenu.add(item("开始/继续", font, () -> gamePanel.startGame()));
        gameMenu.add(item("暂停/继续", font, () -> gamePanel.togglePause()));
        gameMenu.add(item("重新开始", font, () -> gamePanel.restartGame()));
        gameMenu.add(item("排行榜", font, this::showRankings));
        gameMenu.add(item("退出登录", font, this::logout));

        JMenu helpMenu = new JMenu("帮助");
        helpMenu.setFont(font);
        helpMenu.add(item("操作说明", font, () -> JOptionPane.showMessageDialog(this,
                "WASD移动\nJ射击\nH使用核弹\nP暂停/继续\nR重新开始\n空格开始",
                "操作说明",
                JOptionPane.INFORMATION_MESSAGE)));

        menuBar.add(gameMenu);
        menuBar.add(helpMenu);
        setJMenuBar(menuBar);
    }

    private JMenuItem item(String text, Font font, final Runnable action) {
        JMenuItem item = new JMenuItem(text);
        item.setFont(font);
        item.addActionListener(e -> action.run());
        return item;
    }

    private void bindActions() {
        infoPanel.getStartButton().addActionListener(e -> gamePanel.startGame());
        infoPanel.getPauseButton().addActionListener(e -> gamePanel.togglePause());
        infoPanel.getRestartButton().addActionListener(e -> gamePanel.restartGame());
        infoPanel.getRankingButton().addActionListener(e -> showRankings());
        infoPanel.getLogoutButton().addActionListener(e -> logout());
    }

    private void showRankings() {
        List<ScoreBoardEntry> entries = scoreService.topScores(10);
        if (entries.isEmpty()) {
            JOptionPane.showMessageDialog(this, "暂无排行榜记录", "排行榜", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        StringBuilder message = new StringBuilder();
        int rank = 1;
        for (ScoreBoardEntry entry : entries) {
            message.append(rank++)
                    .append(". ")
                    .append(entry.getDisplayName())
                    .append("  得分 ")
                    .append(entry.getScore())
                    .append("  关卡 ")
                    .append(entry.getLevel())
                    .append("  ")
                    .append(entry.getCreatedAt() == null ? "" : DATE_FORMATTER.format(entry.getCreatedAt()))
                    .append('\n');
        }
        JOptionPane.showMessageDialog(this, message.toString(), "排行榜", JOptionPane.INFORMATION_MESSAGE);
    }

    private void logout() {
        int result = JOptionPane.showConfirmDialog(this, "确认退出当前账号？", "退出登录", JOptionPane.YES_NO_OPTION);
        if (result != JOptionPane.YES_OPTION) {
            return;
        }
        new AuthFrame(authService, scoreService).setVisible(true);
        dispose();
    }
}
