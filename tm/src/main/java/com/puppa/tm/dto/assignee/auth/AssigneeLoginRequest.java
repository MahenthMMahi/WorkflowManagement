package com.puppa.tm.dto.assignee.auth;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class AssigneeLoginRequest {
    @NotBlank(message = "Username is required")
    private String username;

    @NotBlank(message = "Password is required")
    private String password;
}
