package com.jtt.otptelegrambotmifi;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class OtpTelegramBotMifiApplication {

    public static void main(String[] args) {
        SpringApplication.run(OtpTelegramBotMifiApplication.class, args);
    }
}
