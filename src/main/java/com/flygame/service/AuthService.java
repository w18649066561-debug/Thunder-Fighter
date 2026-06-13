package com.flygame.service;

import com.flygame.domain.UserAccount;
import com.flygame.mapper.UserAccountMapper;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.regex.Pattern;

@Service
public class AuthService {
    private static final Pattern USERNAME_PATTERN = Pattern.compile("^[a-zA-Z0-9_\\u4e00-\\u9fa5]{3,32}$");

    private final UserAccountMapper userAccountMapper;
    private final PasswordEncoder passwordEncoder;

    public AuthService(UserAccountMapper userAccountMapper, PasswordEncoder passwordEncoder) {
        this.userAccountMapper = userAccountMapper;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public UserAccount register(String username, String displayName, String password, String confirmPassword) {
        String cleanUsername = normalize(username);
        String cleanDisplayName = normalize(displayName);
        validateUsername(cleanUsername);
        validateDisplayName(cleanDisplayName);
        validatePassword(password, confirmPassword);

        if (userAccountMapper.findByUsername(cleanUsername) != null) {
            throw new IllegalArgumentException("用户名已存在");
        }

        UserAccount account = new UserAccount();
        account.setUsername(cleanUsername);
        account.setDisplayName(cleanDisplayName);
        account.setPasswordHash(passwordEncoder.encode(password));
        try {
            userAccountMapper.insert(account);
        } catch (DuplicateKeyException ex) {
            throw new IllegalArgumentException("用户名已存在");
        }
        return userAccountMapper.findById(account.getId());
    }

    @Transactional
    public UserAccount login(String username, String password) {
        String cleanUsername = normalize(username);
        UserAccount account = userAccountMapper.findByUsername(cleanUsername);
        if (account == null || password == null || !passwordEncoder.matches(password, account.getPasswordHash())) {
            throw new IllegalArgumentException("用户名或密码错误");
        }
        userAccountMapper.updateLastLoginAt(account.getId());
        return userAccountMapper.findById(account.getId());
    }

    private void validateUsername(String username) {
        if (!USERNAME_PATTERN.matcher(username).matches()) {
            throw new IllegalArgumentException("用户名需为 3-32 位中文、字母、数字或下划线");
        }
    }

    private void validateDisplayName(String displayName) {
        if (displayName.length() < 1 || displayName.length() > 32) {
            throw new IllegalArgumentException("昵称需为 1-32 位");
        }
    }

    private void validatePassword(String password, String confirmPassword) {
        if (password == null || password.length() < 6 || password.length() > 72) {
            throw new IllegalArgumentException("密码长度需为 6-72 位");
        }
        if (!password.equals(confirmPassword)) {
            throw new IllegalArgumentException("两次输入的密码不一致");
        }
    }

    private String normalize(String value) {
        return value == null ? "" : value.trim();
    }
}
