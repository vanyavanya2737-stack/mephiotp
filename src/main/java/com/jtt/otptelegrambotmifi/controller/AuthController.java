package com.jtt.otptelegrambotmifi.controller;

import com.jtt.otptelegrambotmifi.dto.LoginRequest;
import com.jtt.otptelegrambotmifi.dto.LoginResponse;
import com.jtt.otptelegrambotmifi.dto.RegisterRequest;
import com.jtt.otptelegrambotmifi.service.AuthService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/register")
    public ResponseEntity<String> register(@RequestBody RegisterRequest request) {
        authService.register(request);
        return ResponseEntity.ok("User registered successfully");
    }

    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(@RequestBody LoginRequest request) {
        String token = authService.login(request);
        return ResponseEntity.ok(new LoginResponse(token));
    }
}
