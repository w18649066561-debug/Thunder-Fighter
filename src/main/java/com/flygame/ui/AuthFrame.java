package com.flygame.ui;

import com.flygame.domain.UserAccount;
import com.flygame.service.AuthService;
import com.flygame.service.ScoreService;
import com.flygame.util.AssetLoader;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTabbedPane;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;

public class AuthFrame extends JFrame {
    private final AuthService authService;
    private final ScoreService scoreService;

    private final JTextField loginUsername = new JTextField();
    private final JPasswordField loginPassword = new JPasswordField();
    private final JLabel loginMessage = messageLabel();

    private final JTextField registerUsername = new JTextField();
    private final JTextField registerDisplayName = new JTextField();
    private final JPasswordField registerPassword = new JPasswordField();
    private final JPasswordField registerConfirmPassword = new JPasswordField();
    private final JLabel registerMessage = messageLabel();

    private JTabbedPane tabs;

    public AuthFrame(AuthService authService, ScoreService scoreService) {
        this.authService = authService;
        this.scoreService = scoreService;
        setTitle("雷霆战机 - 账号登录");
        setIconImage(AssetLoader.load("/assets/hero.png", 64, 64, Color.BLUE, "H"));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(500, 430);
        setResizable(false);
        setLocationRelativeTo(null);
        setContentPane(createContent());
    }

    private JPanel createContent() {
        JPanel root = new JPanel(new BorderLayout(0, 18));
        root.setBackground(new Color(22, 26, 34));
        root.setBorder(BorderFactory.createEmptyBorder(26, 34, 30, 34));

        JLabel title = new JLabel("雷霆战机", SwingConstants.CENTER);
        title.setFont(new Font("微软雅黑", Font.BOLD, 34));
        title.setForeground(Color.WHITE);
        root.add(title, BorderLayout.NORTH);

        tabs = new JTabbedPane();
        tabs.setFont(new Font("微软雅黑", Font.BOLD, 16));
        tabs.addTab("登录", createLoginPanel());
        tabs.addTab("注册", createRegisterPanel());
        root.add(tabs, BorderLayout.CENTER);
        return root;
    }

    private JPanel createLoginPanel() {
        JPanel panel = formPanel();
        GridBagConstraints gbc = constraints();
        addRow(panel, gbc, 0, "用户名", loginUsername);
        addRow(panel, gbc, 1, "密码", loginPassword);
        addMessage(panel, gbc, 2, loginMessage);

        JButton loginButton = primaryButton("登录并进入游戏");
        JButton exitButton = secondaryButton("退出");
        addButtons(panel, gbc, 3, loginButton, exitButton);
        loginButton.addActionListener(e -> login());
        exitButton.addActionListener(e -> System.exit(0));
        getRootPane().setDefaultButton(loginButton);
        return panel;
    }

    private JPanel createRegisterPanel() {
        JPanel panel = formPanel();
        GridBagConstraints gbc = constraints();
        addRow(panel, gbc, 0, "用户名", registerUsername);
        addRow(panel, gbc, 1, "昵称", registerDisplayName);
        addRow(panel, gbc, 2, "密码", registerPassword);
        addRow(panel, gbc, 3, "确认密码", registerConfirmPassword);
        addMessage(panel, gbc, 4, registerMessage);

        JButton registerButton = primaryButton("注册账号");
        JButton backButton = secondaryButton("返回登录");
        addButtons(panel, gbc, 5, registerButton, backButton);
        registerButton.addActionListener(e -> register());
        backButton.addActionListener(e -> tabs.setSelectedIndex(0));
        return panel;
    }

    private JPanel formPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setOpaque(false);
        panel.setBorder(BorderFactory.createEmptyBorder(16, 12, 10, 12));
        return panel;
    }

    private GridBagConstraints constraints() {
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(9, 8, 9, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        return gbc;
    }

    private void addRow(JPanel panel, GridBagConstraints gbc, int row, String labelText, JTextField field) {
        JLabel label = new JLabel(labelText);
        label.setFont(new Font("微软雅黑", Font.PLAIN, 16));
        label.setForeground(Color.WHITE);
        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.weightx = 0;
        gbc.gridwidth = 1;
        panel.add(label, gbc);

        field.setFont(new Font("微软雅黑", Font.PLAIN, 16));
        gbc.gridx = 1;
        gbc.weightx = 1;
        panel.add(field, gbc);
    }

    private void addMessage(JPanel panel, GridBagConstraints gbc, int row, JLabel label) {
        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.gridwidth = 2;
        label.setText(" ");
        panel.add(label, gbc);
    }

    private void addButtons(JPanel panel, GridBagConstraints gbc, int row, JButton left, JButton right) {
        JPanel buttons = new JPanel(new GridBagLayout());
        buttons.setOpaque(false);
        GridBagConstraints bg = new GridBagConstraints();
        bg.insets = new Insets(0, 6, 0, 6);
        bg.fill = GridBagConstraints.HORIZONTAL;
        bg.weightx = 1;
        buttons.add(left, bg);
        buttons.add(right, bg);

        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.gridwidth = 2;
        panel.add(buttons, gbc);
    }

    private JButton primaryButton(String text) {
        JButton button = new JButton(text);
        button.setFont(new Font("微软雅黑", Font.BOLD, 16));
        button.setFocusPainted(false);
        return button;
    }

    private JButton secondaryButton(String text) {
        JButton button = new JButton(text);
        button.setFont(new Font("微软雅黑", Font.PLAIN, 16));
        button.setFocusPainted(false);
        return button;
    }

    private JLabel messageLabel() {
        JLabel label = new JLabel(" ", SwingConstants.CENTER);
        label.setFont(new Font("微软雅黑", Font.PLAIN, 14));
        return label;
    }

    private void login() {
        try {
            UserAccount user = authService.login(loginUsername.getText(), read(loginPassword));
            openGame(user);
        } catch (RuntimeException ex) {
            setMessage(loginMessage, ex.getMessage(), true);
        } finally {
            loginPassword.setText("");
        }
    }

    private void register() {
        try {
            UserAccount user = authService.register(
                    registerUsername.getText(),
                    registerDisplayName.getText(),
                    read(registerPassword),
                    read(registerConfirmPassword));
            loginUsername.setText(user.getUsername());
            setMessage(loginMessage, "注册成功，请输入密码登录", false);
            setMessage(registerMessage, "注册成功", false);
            registerPassword.setText("");
            registerConfirmPassword.setText("");
            tabs.setSelectedIndex(0);
        } catch (RuntimeException ex) {
            setMessage(registerMessage, ex.getMessage(), true);
        }
    }

    private String read(JPasswordField field) {
        return new String(field.getPassword());
    }

    private void setMessage(JLabel label, String message, boolean error) {
        label.setForeground(error ? new Color(255, 120, 120) : new Color(98, 214, 144));
        label.setText(message == null || message.trim().length() == 0 ? "操作失败" : message);
    }

    private void openGame(UserAccount user) {
        GameFrame gameFrame = new GameFrame(user, authService, scoreService);
        gameFrame.setVisible(true);
        dispose();
    }
}
