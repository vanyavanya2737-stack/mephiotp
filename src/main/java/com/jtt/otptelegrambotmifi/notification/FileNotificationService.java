package com.jtt.otptelegrambotmifi.notification;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.LocalDateTime;

@Service
@Slf4j
public class FileNotificationService implements NotificationService {

    private static final Path OTP_FILE = Path.of("otp_codes.txt");

    @Override
    public void sendCode(String destination, String code) {
        String line = String.format("[%s] destination=%s code=%s%n",
                LocalDateTime.now(), destination, code);
        try {
            Files.writeString(OTP_FILE, line, StandardOpenOption.CREATE, StandardOpenOption.APPEND);
            log.info("OTP code saved to file for destination={}", destination);
        } catch (IOException e) {
            log.error("Failed to write OTP code to file: {}", e.getMessage(), e);
            throw new RuntimeException("Failed to write OTP to file", e);
        }
    }
}
