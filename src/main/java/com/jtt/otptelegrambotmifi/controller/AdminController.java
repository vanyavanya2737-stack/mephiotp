package com.jtt.otptelegrambotmifi.controller;

import com.jtt.otptelegrambotmifi.dto.OtpConfigRequest;
import com.jtt.otptelegrambotmifi.entity.User;
import com.jtt.otptelegrambotmifi.service.OtpService;
import com.jtt.otptelegrambotmifi.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin")
@PreAuthorize("hasRole('ADMIN')")
@RequiredArgsConstructor
public class AdminController {

    private final UserService userService;
    private final OtpService otpService;

    @GetMapping("/users")
    public ResponseEntity<List<User>> listUsers() {
        return ResponseEntity.ok(userService.getAllNonAdmins());
    }

    @DeleteMapping("/users/{id}")
    public ResponseEntity<String> deleteUser(@PathVariable Long id) {
        userService.deleteUser(id);
        return ResponseEntity.ok("User deleted");
    }

    @PutMapping("/otp-config")
    public ResponseEntity<String> updateOtpConfig(@RequestBody OtpConfigRequest request) {
        otpService.updateConfig(request);
        return ResponseEntity.ok("OTP configuration updated");
    }
}
