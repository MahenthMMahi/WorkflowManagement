package com.puppa.tm.dto.user.login;

import lombok.Data;

@Data
public class LoginRequest {
    private String username;
    private String password;
}
