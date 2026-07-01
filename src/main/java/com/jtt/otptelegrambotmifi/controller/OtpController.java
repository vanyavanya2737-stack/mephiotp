package com.jtt.otptelegrambotmifi.controller;

import com.jtt.otptelegrambotmifi.dto.GenerateOtpRequest;
import com.jtt.otptelegrambotmifi.dto.ValidateOtpRequest;
import com.jtt.otptelegrambotmifi.service.OtpService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/otp")
@PreAuthorize("hasRole('USER')")
@RequiredArgsConstructor
public class OtpController {

    private final OtpService otpService;

    @PostMapping("/generate")
    public ResponseEntity<String> generate(
            @AuthenticationPrincipal UserDetails userDetails,
            @RequestBody GenerateOtpRequest request) {
        otpService.generateAndSend(userDetails.getUsername(), request);
        return ResponseEntity.ok("OTP generated and sent");
    }

    @PostMapping("/validate")
    public ResponseEntity<String> validate(
            @AuthenticationPrincipal UserDetails userDetails,
            @RequestBody ValidateOtpRequest request) {
        boolean valid = otpService.validate(userDetails.getUsername(), request);
        return valid
                ? ResponseEntity.ok("OTP is valid")
                : ResponseEntity.badRequest().body("OTP is invalid or expired");
    }
}
