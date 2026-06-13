package com.flygame;

import com.flygame.service.AuthService;
import com.flygame.service.ScoreService;
import com.flygame.ui.AuthFrame;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.builder.SpringApplicationBuilder;

import javax.swing.SwingUtilities;

@SpringBootApplication
@MapperScan("com.flygame.mapper")
public class FlyGameBootApplication implements CommandLineRunner {
    private final AuthService authService;
    private final ScoreService scoreService;
    private final boolean uiEnabled;

    public FlyGameBootApplication(AuthService authService,
                                  ScoreService scoreService,
                                  @Value("${flygame.ui.enabled:true}") boolean uiEnabled) {
        this.authService = authService;
        this.scoreService = scoreService;
        this.uiEnabled = uiEnabled;
    }

    public static void main(String[] args) {
        new SpringApplicationBuilder(FlyGameBootApplication.class)
                .headless(false)
                .run(args);
    }

    @Override
    public void run(String... args) {
        if (!uiEnabled) {
            return;
        }
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                new AuthFrame(authService, scoreService).setVisible(true);
            }
        });
    }
}
