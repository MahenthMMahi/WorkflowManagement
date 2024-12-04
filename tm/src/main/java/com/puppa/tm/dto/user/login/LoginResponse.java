package com.puppa.tm.dto.user.login;

import lombok.Data;

@Data
public class LoginResponse {
    private String username;
    private String token;

    public LoginResponse (final String username, final String token) {
        this.username = username;
        this.token = token;
    }
}
