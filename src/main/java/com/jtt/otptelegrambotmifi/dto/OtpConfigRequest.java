package com.jtt.otptelegrambotmifi.dto;

import lombok.Data;

@Data
public class OtpConfigRequest {
    private int codeLength;
    private int ttlSeconds;
}
