package com.puppa.tm.service.assignee.auth;

import com.puppa.tm.dto.assignee.auth.*;
import com.puppa.tm.entity.assignee.Assignee;
import com.puppa.tm.repository.assignee.AssigneeRepository;
import com.puppa.tm.utility.JwtTokenUtil;
import com.puppa.tm.utility.constants.MessageConstants;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

@Service
public class AssigneeAuthService {

    private final AssigneeRepository assigneeRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenUtil jwtTokenUtil;
    private final AuthenticationManager authenticationManager;

    @Autowired
    public AssigneeAuthService(AssigneeRepository assigneeRepository, 
                               PasswordEncoder passwordEncoder,
                               JwtTokenUtil jwtTokenUtil,
                               AuthenticationManager authenticationManager) {
        this.assigneeRepository = assigneeRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtTokenUtil = jwtTokenUtil;
        this.authenticationManager = authenticationManager;
    }

    public AssigneeAuthResponse login(AssigneeLoginRequest request) {
        Assignee assignee = assigneeRepository.findByUsernameAndIsDeletedFalse(request.getUsername())
                .orElseThrow(() -> new IllegalArgumentException(MessageConstants.INVALID_CREDENTIALS));

        if (!assignee.getActive()) {
            throw new IllegalArgumentException("Account is disabled");
        }

        if (assignee.getAccountLocked()) {
            throw new IllegalArgumentException("Account is locked due to repeated failed attempts");
        }

        if (!passwordEncoder.matches(request.getPassword(), assignee.getPassword())) {
            handleFailedLogin(assignee);
            throw new IllegalArgumentException(MessageConstants.INVALID_CREDENTIALS);
        }

        // Reset failed attempts on success
        assignee.setFailedLoginAttempts(0);
        assignee.setLastLoginAt(LocalDateTime.now());
        assigneeRepository.save(assignee);

        return generateAuthResponse(assignee);
    }

    private void handleFailedLogin(Assignee assignee) {
        int attempts = assignee.getFailedLoginAttempts() + 1;
        assignee.setFailedLoginAttempts(attempts);
        if (attempts >= 5) {
            assignee.setAccountLocked(true);
        }
        assigneeRepository.save(assignee);
    }

    public AssigneeAuthResponse generateAuthResponse(Assignee assignee) {
        Map<String, Object> claims = new HashMap<>();
        claims.put("userId", assignee.getId());
        claims.put("email", assignee.getEmail());
        claims.put("name", assignee.getName());
        claims.put("companyId", assignee.getCompany().getId());
        claims.put("type", "ASSIGNEE");

        String token = jwtTokenUtil.generateToken(assignee.getUsername(), claims, Collections.singletonList("ASSIGNEE"));

        return AssigneeAuthResponse.builder()
                .accessToken(token)
                .id(assignee.getId())
                .username(assignee.getUsername())
                .email(assignee.getEmail())
                .name(assignee.getName())
                .role("ASSIGNEE")
                .companyId(assignee.getCompany().getId())
                .forcePasswordChange(assignee.getForcePasswordChange())
                .build();
    }

    @Transactional
    public void changePassword(Long assigneeId, ChangePasswordRequest request) {
        Assignee assignee = assigneeRepository.findById(assigneeId)
                .orElseThrow(() -> new IllegalArgumentException(MessageConstants.ASSIGNEE_NOT_FOUND));

        if (!passwordEncoder.matches(request.getOldPassword(), assignee.getPassword())) {
            throw new IllegalArgumentException("Invalid old password");
        }

        if (!request.getNewPassword().equals(request.getConfirmPassword())) {
            throw new IllegalArgumentException("Passwords do not match");
        }

        assignee.setPassword(passwordEncoder.encode(request.getNewPassword()));
        assignee.setForcePasswordChange(false);
        assigneeRepository.save(assignee);
    }

    @Transactional
    public void resetPassword(ResetPasswordRequest request) {
        // Admin authorization check should be handled at controller level (@PreAuthorize)
        Assignee assignee = assigneeRepository.findById(request.getAssigneeId())
                .orElseThrow(() -> new IllegalArgumentException(MessageConstants.ASSIGNEE_NOT_FOUND));

        assignee.setPassword(passwordEncoder.encode(request.getNewTemporaryPassword()));
        assignee.setForcePasswordChange(true);
        assignee.setAccountLocked(false);
        assignee.setFailedLoginAttempts(0);
        assigneeRepository.save(assignee);
    }
}
