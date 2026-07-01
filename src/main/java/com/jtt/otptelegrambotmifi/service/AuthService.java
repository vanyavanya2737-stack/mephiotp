package com.jtt.otptelegrambotmifi.service;

import com.jtt.otptelegrambotmifi.dao.UserDao;
import com.jtt.otptelegrambotmifi.dto.LoginRequest;
import com.jtt.otptelegrambotmifi.dto.RegisterRequest;
import com.jtt.otptelegrambotmifi.entity.User;
import com.jtt.otptelegrambotmifi.enums.Role;
import com.jtt.otptelegrambotmifi.security.JwtUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class AuthService {

    private final UserDao userDao;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    public void register(RegisterRequest request) {
        if (userDao.findByLogin(request.getLogin()).isPresent()) {
            throw new IllegalArgumentException("Login already taken: " + request.getLogin());
        }
        if (request.getRole() == Role.ADMIN && userDao.existsByRole(Role.ADMIN)) {
            throw new IllegalStateException("Admin already exists");
        }
        User user = User.builder()
                .login(request.getLogin())
                .passwordHash(passwordEncoder.encode(request.getPassword()))
                .role(request.getRole())
                .email(request.getEmail())
                .phone(request.getPhone())
                .telegramChatId(request.getTelegramChatId())
                .build();
        userDao.save(user);
        log.info("Registered new user login={} role={}", user.getLogin(), user.getRole());
    }

    public String login(LoginRequest request) {
        User user = userDao.findByLogin(request.getLogin())
                .orElseThrow(() -> new IllegalArgumentException("Invalid credentials"));
        if (!passwordEncoder.matches(request.getPassword(), user.getPasswordHash())) {
            throw new IllegalArgumentException("Invalid credentials");
        }
        String token = jwtUtil.generateToken(user.getLogin(), user.getRole().name());
        log.info("User logged in: {}", user.getLogin());
        return token;
    }
}
