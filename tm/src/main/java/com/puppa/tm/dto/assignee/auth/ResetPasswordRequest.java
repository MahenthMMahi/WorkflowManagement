package com.puppa.tm.dto.assignee.auth;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class ResetPasswordRequest {
    @NotNull(message = "Assignee ID is required")
    private Long assigneeId;

    @NotBlank(message = "New temporary password is required")
    private String newTemporaryPassword;
}
