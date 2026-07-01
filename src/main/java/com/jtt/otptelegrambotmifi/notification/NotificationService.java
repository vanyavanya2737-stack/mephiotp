package com.jtt.otptelegrambotmifi.notification;

public interface NotificationService {
    void sendCode(String destination, String code);
}
