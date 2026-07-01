package com.jtt.otptelegrambotmifi.service;

import com.jtt.otptelegrambotmifi.dao.OtpCodeDao;
import com.jtt.otptelegrambotmifi.dao.OtpConfigDao;
import com.jtt.otptelegrambotmifi.dao.UserDao;
import com.jtt.otptelegrambotmifi.dto.GenerateOtpRequest;
import com.jtt.otptelegrambotmifi.dto.OtpConfigRequest;
import com.jtt.otptelegrambotmifi.dto.ValidateOtpRequest;
import com.jtt.otptelegrambotmifi.entity.OtpCode;
import com.jtt.otptelegrambotmifi.entity.OtpConfig;
import com.jtt.otptelegrambotmifi.entity.User;
import com.jtt.otptelegrambotmifi.enums.OtpStatus;
import com.jtt.otptelegrambotmifi.notification.EmailNotificationService;
import com.jtt.otptelegrambotmifi.notification.FileNotificationService;
import com.jtt.otptelegrambotmifi.notification.SmsNotificationService;
import com.jtt.otptelegrambotmifi.notification.TelegramNotificationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.security.SecureRandom;
import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
@Slf4j
public class OtpService {

    private final OtpCodeDao otpCodeDao;
    private final OtpConfigDao otpConfigDao;
    private final UserDao userDao;
    private final EmailNotificationService emailService;
    private final SmsNotificationService smsService;
    private final TelegramNotificationService telegramService;
    private final FileNotificationService fileService;

    private static final SecureRandom RANDOM = new SecureRandom();

    public void generateAndSend(String login, GenerateOtpRequest request) {
        User user = userDao.findByLogin(login)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
        OtpConfig config = otpConfigDao.get();

        String code = generateCode(config.getCodeLength());
        LocalDateTime now = LocalDateTime.now();
        OtpCode otpCode = OtpCode.builder()
                .userId(user.getId())
                .operationId(request.getOperationId())
                .code(code)
                .status(OtpStatus.ACTIVE)
                .createdAt(now)
                .expiresAt(now.plusSeconds(config.getTtlSeconds()))
                .build();
        otpCodeDao.save(otpCode);
        log.info("Generated OTP for user={} operation={}", login, request.getOperationId());

        String destination = request.getDestination();
        switch (request.getChannel()) {
            case EMAIL    -> emailService.sendCode(destination, code);
            case SMS      -> smsService.sendCode(destination, code);
            case TELEGRAM -> telegramService.sendCode(destination, code);
            case FILE     -> fileService.sendCode(login, code);
        }
    }

    public boolean validate(String login, ValidateOtpRequest request) {
        User user = userDao.findByLogin(login)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        OtpCode otpCode = otpCodeDao
                .findActiveByUserAndOperation(user.getId(), request.getOperationId())
                .orElse(null);

        if (otpCode == null) {
            log.warn("No active OTP for user={} operation={}", login, request.getOperationId());
            return false;
        }
        if (otpCode.getExpiresAt().isBefore(LocalDateTime.now())) {
            otpCodeDao.updateStatus(otpCode.getId(), OtpStatus.EXPIRED);
            log.warn("OTP expired for user={} operation={}", login, request.getOperationId());
            return false;
        }
        if (!otpCode.getCode().equals(request.getCode())) {
            log.warn("Wrong OTP code for user={} operation={}", login, request.getOperationId());
            return false;
        }

        otpCodeDao.updateStatus(otpCode.getId(), OtpStatus.USED);
        log.info("OTP validated successfully for user={} operation={}", login, request.getOperationId());
        return true;
    }

    public void updateConfig(OtpConfigRequest request) {
        otpConfigDao.update(request.getCodeLength(), request.getTtlSeconds());
        log.info("OTP config updated: length={} ttl={}s", request.getCodeLength(), request.getTtlSeconds());
    }

    private String generateCode(int length) {
        StringBuilder sb = new StringBuilder(length);
        for (int i = 0; i < length; i++) {
            sb.append(RANDOM.nextInt(10));
        }
        return sb.toString();
    }
}
