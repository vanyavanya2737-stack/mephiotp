package com.jtt.otptelegrambotmifi.scheduler;

import com.jtt.otptelegrambotmifi.dao.OtpCodeDao;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class OtpExpirationScheduler {

    private final OtpCodeDao otpCodeDao;

    @Scheduled(fixedRateString = "${otp.expiration.check-interval-ms}")
    public void expireOverdueCodes() {
        int count = otpCodeDao.expireOverdue();
        if (count > 0) {
            log.info("Marked {} OTP code(s) as EXPIRED", count);
        }
    }
}
