package com.puppa.tm.controller.assignee;

import com.puppa.tm.dto.assignee.auth.*;
import com.puppa.tm.dto.common.ApiResponse;
import com.puppa.tm.service.assignee.auth.AssigneeAuthService;
import com.puppa.tm.utility.constants.MessageConstants;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/assignee/auth")
public class AssigneeAuthController {

    private final AssigneeAuthService assigneeAuthService;

    @Autowired
    public AssigneeAuthController(AssigneeAuthService assigneeAuthService) {
        this.assigneeAuthService = assigneeAuthService;
    }

    @PostMapping("/login")
    public ResponseEntity<ApiResponse<AssigneeAuthResponse>> login(@Valid @RequestBody AssigneeLoginRequest request) {
        try {
            AssigneeAuthResponse response = assigneeAuthService.login(request);
            return ResponseEntity.ok(new ApiResponse<>(true, MessageConstants.LOGIN_SUCCESS, response));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(new ApiResponse<>(false, e.getMessage(), null));
        }
    }

    @PostMapping("/change-password")
    public ResponseEntity<ApiResponse<Void>> changePassword(
            @Valid @RequestBody ChangePasswordRequest request,
            @RequestParam Long assigneeId) { // In real scenario, extract from principal
        try {
            assigneeAuthService.changePassword(assigneeId, request);
            return ResponseEntity.ok(new ApiResponse<>(true, "Password updated successfully", null));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(new ApiResponse<>(false, e.getMessage(), null));
        }
    }

    @PostMapping("/forgot-password")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<Void>> resetPassword(@Valid @RequestBody ResetPasswordRequest request) {
        try {
            assigneeAuthService.resetPassword(request);
            return ResponseEntity.ok(new ApiResponse<>(true, "Password reset successfully", null));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(new ApiResponse<>(false, e.getMessage(), null));
        }
    }
}
