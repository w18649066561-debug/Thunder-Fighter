package com.flygame.ui;

import com.flygame.game.GameSnapshot;
import com.flygame.game.GameState;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;

public class InfoPanel extends JPanel {
    private final JLabel playerLabel = label("玩家: -", 19, Font.BOLD);
    private final JLabel stateLabel = label("状态: 待开始", 21, Font.BOLD);
    private final JLabel scoreLabel = label("得分: 0", 22, Font.BOLD);
    private final JLabel bestScoreLabel = label("最高分: 0", 19, Font.PLAIN);
    private final JLabel lifeLabel = label("生命: 5", 19, Font.PLAIN);
    private final JLabel levelLabel = label("关卡: 1", 19, Font.PLAIN);
    private final JLabel bombsLabel = label("核弹: 1", 19, Font.PLAIN);
    private final JLabel passedLabel = label("漏过敌机: 0", 18, Font.PLAIN);
    private final JLabel activeEnemyLabel = label("当前敌机: 0", 18, Font.PLAIN);
    private final JLabel timeLabel = label("时间: 0 秒", 18, Font.PLAIN);

    private final JButton startButton = button("开始");
    private final JButton pauseButton = button("暂停");
    private final JButton restartButton = button("重新开始");
    private final JButton rankingButton = button("排行榜");
    private final JButton logoutButton = button("退出登录");

    public InfoPanel(String displayName) {
        setPreferredSize(new Dimension(300, 0));
        setBackground(new Color(29, 33, 43));
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setBorder(new EmptyBorder(22, 20, 22, 20));

        JLabel title = label("游戏信息", 30, Font.BOLD);
        addCentered(title);
        addGap(18);

        playerLabel.setText("玩家: " + displayName);
        addCentered(playerLabel);
        addGap(24);
        addCentered(stateLabel);
        addGap(16);
        addCentered(scoreLabel);
        addGap(12);
        addCentered(bestScoreLabel);
        addGap(24);

        addCentered(lifeLabel);
        addGap(10);
        addCentered(levelLabel);
        addGap(10);
        addCentered(bombsLabel);
        addGap(10);
        addCentered(passedLabel);
        addGap(10);
        addCentered(activeEnemyLabel);
        addGap(10);
        addCentered(timeLabel);
        addGap(24);

        addButton(startButton);
        addButton(pauseButton);
        addButton(restartButton);
        addButton(rankingButton);
        add(Box.createVerticalGlue());
        addButton(logoutButton);
        updateButtons(GameState.READY);
    }

    public void update(GameSnapshot snapshot) {
        stateLabel.setText("状态: " + snapshot.getState().getText());
        scoreLabel.setText("得分: " + snapshot.getScore());
        lifeLabel.setText("生命: " + snapshot.getLife());
        levelLabel.setText("关卡: " + snapshot.getLevel());
        bombsLabel.setText("核弹: " + snapshot.getBombs());
        passedLabel.setText("漏过敌机: " + snapshot.getPassedEnemies());
        activeEnemyLabel.setText("当前敌机: " + snapshot.getActiveEnemies());
        timeLabel.setText("时间: " + snapshot.getPlayedSeconds() + " 秒");
        updateButtons(snapshot.getState());
    }

    public void setBestScore(int bestScore) {
        bestScoreLabel.setText("最高分: " + bestScore);
    }

    public JButton getStartButton() {
        return startButton;
    }

    public JButton getPauseButton() {
        return pauseButton;
    }

    public JButton getRestartButton() {
        return restartButton;
    }

    public JButton getRankingButton() {
        return rankingButton;
    }

    public JButton getLogoutButton() {
        return logoutButton;
    }

    private JLabel label(String text, int size, int style) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("宋体", style, size));
        label.setForeground(Color.WHITE);
        label.setAlignmentX(Component.CENTER_ALIGNMENT);
        return label;
    }

    private JButton button(String text) {
        JButton button = new JButton(text);
        button.setFont(new Font("微软雅黑", Font.BOLD, 15));
        button.setFocusPainted(false);
        button.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        button.setAlignmentX(Component.CENTER_ALIGNMENT);
        return button;
    }

    private void addCentered(Component component) {
        component.setMaximumSize(new Dimension(Integer.MAX_VALUE, component.getPreferredSize().height + 6));
        add(component);
    }

    private void addButton(JButton button) {
        add(button);
        addGap(10);
    }

    private void addGap(int height) {
        add(Box.createVerticalStrut(height));
    }

    private void updateButtons(GameState state) {
        if (state == GameState.READY) {
            startButton.setText("开始游戏");
            startButton.setEnabled(true);
            pauseButton.setText("暂停");
            pauseButton.setEnabled(false);
        } else if (state == GameState.RUNNING) {
            startButton.setText("游戏中");
            startButton.setEnabled(false);
            pauseButton.setText("暂停");
            pauseButton.setEnabled(true);
        } else if (state == GameState.PAUSED) {
            startButton.setText("继续游戏");
            startButton.setEnabled(true);
            pauseButton.setText("继续");
            pauseButton.setEnabled(true);
        } else {
            startButton.setText("再来一局");
            startButton.setEnabled(true);
            pauseButton.setText("暂停");
            pauseButton.setEnabled(false);
        }
    }
}
