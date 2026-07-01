package com.jtt.otptelegrambotmifi.notification;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;

@Service
@Slf4j
public class TelegramNotificationService implements NotificationService {

    private final String botToken;

    public TelegramNotificationService(@Value("${telegram.bot.token}") String botToken) {
        this.botToken = botToken;
    }

    @Override
    public void sendCode(String chatId, String code) {
        String text = "Your OTP code: " + code;
        String url = String.format(
                "https://api.telegram.org/bot%s/sendMessage?chat_id=%s&text=%s",
                botToken, chatId, URLEncoder.encode(text, StandardCharsets.UTF_8));

        HttpClient client = HttpClient.newHttpClient();
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .GET()
                .build();

        try {
            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() != 200) {
                log.error("Telegram API error. Status: {}, body: {}", response.statusCode(), response.body());
                throw new RuntimeException("Telegram API returned status " + response.statusCode());
            }
            log.info("Telegram OTP sent to chatId={}", chatId);
        } catch (InterruptedException e) {
            log.error("Interrupted while sending Telegram message: {}", e.getMessage(), e);
            Thread.currentThread().interrupt();
            throw new RuntimeException("Interrupted while sending Telegram message", e);
        } catch (IOException e) {
            log.error("IO error sending Telegram message: {}", e.getMessage(), e);
            throw new RuntimeException("Failed to send Telegram message", e);
        }
    }
}
