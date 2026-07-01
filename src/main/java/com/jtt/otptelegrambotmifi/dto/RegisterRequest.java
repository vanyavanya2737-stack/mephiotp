package com.jtt.otptelegrambotmifi.dto;

import com.jtt.otptelegrambotmifi.enums.Role;
import lombok.Data;

@Data
public class RegisterRequest {
    private String login;
    private String password;
    private Role role;
    private String email;
    private String phone;
    private String telegramChatId;
}
