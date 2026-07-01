package com.jtt.otptelegrambotmifi.dto;

import lombok.Data;

@Data
public class ValidateOtpRequest {
    private String operationId;
    private String code;
}
