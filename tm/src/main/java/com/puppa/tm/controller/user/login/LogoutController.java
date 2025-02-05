package com.puppa.tm.controller.user.login;

import com.puppa.tm.dto.common.ApiResponse;
import com.puppa.tm.utility.constants.MessageConstants;
import com.puppa.tm.service.user.login.TokenBlacklistService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
public class LogoutController {

    private final TokenBlacklistService tokenBlacklistService;

    public LogoutController(TokenBlacklistService tokenBlacklistService) {
        this.tokenBlacklistService = tokenBlacklistService;
    }

    @PostMapping("/logout")
    public ResponseEntity<ApiResponse<String>> logout(HttpServletRequest request) {
        String authHeader = request.getHeader("Authorization");
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            String token = authHeader.substring(7);

            // Assume a fixed expiration time for blacklisting (in seconds)
            long defaultExpirationInSeconds = 24 * 60 * 60; // 1 day

            // Blacklist the token
            tokenBlacklistService.blacklistToken(token, defaultExpirationInSeconds);

            // Clear SecurityContext
            SecurityContextHolder.clearContext();

            // Return a success response
            return ResponseEntity.ok(new ApiResponse<>(true, MessageConstants.LOGOUT_SUCCESS, null));
        }

        // Return a failure response
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(new ApiResponse<>(false, MessageConstants.LOGOUT_FAILURE, null));
    }
}
