package com.jtt.otptelegrambotmifi.dto;

import com.jtt.otptelegrambotmifi.enums.NotificationChannel;
import lombok.Data;

@Data
public class GenerateOtpRequest {
    private String operationId;
    private NotificationChannel channel;
    private String destination;
}
