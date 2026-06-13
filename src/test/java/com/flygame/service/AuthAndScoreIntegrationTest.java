package com.flygame.service;

import com.flygame.domain.ScoreBoardEntry;
import com.flygame.domain.UserAccount;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(properties = "flygame.ui.enabled=false")
public class AuthAndScoreIntegrationTest {
    @Autowired
    private AuthService authService;

    @Autowired
    private ScoreService scoreService;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Test
    public void registerLoginAndSaveScore() {
        String username = "test_" + System.currentTimeMillis();
        try {
            UserAccount registered = authService.register(username, "测试玩家", "secret123", "secret123");
            UserAccount loggedIn = authService.login(username, "secret123");
            scoreService.saveScore(loggedIn, 25, 3, 80);

            assertThat(registered.getId()).isNotNull();
            assertThat(loggedIn.getPasswordHash()).isNotEqualTo("secret123");
            assertThat(scoreService.bestScore(loggedIn)).isEqualTo(25);

            List<ScoreBoardEntry> topScores = scoreService.topScores(10);
            assertThat(topScores).anyMatch(entry -> username.equals(entry.getUsername()) && entry.getScore() == 25);
        } finally {
            jdbcTemplate.update("DELETE FROM users WHERE username = ?", username);
        }
    }
}
