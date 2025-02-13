package com.puppa.tm.service.user.login;

import com.puppa.tm.dto.user.login.LoginRequest;
import com.puppa.tm.dto.user.login.LoginResponse;
import com.puppa.tm.entity.user.User;
import com.puppa.tm.repository.user.UserRepository;
import com.puppa.tm.utility.JwtTokenUtil;
import com.puppa.tm.utility.constants.MessageConstants;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

@Service
public class UserLoginService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenUtil jwtTokenUtil;

    @Autowired
    public UserLoginService(final UserRepository userRepository, final PasswordEncoder passwordEncoder,
                            final JwtTokenUtil jwtTokenUtil) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtTokenUtil = jwtTokenUtil;
    }

    public LoginResponse login(final LoginRequest loginRequest) {
        // Find user by username or email
        User user = userRepository.findUser(loginRequest.getUsernameOrEmail(), loginRequest.getUsernameOrEmail())
                .orElseThrow(() -> new IllegalArgumentException(MessageConstants.INVALID_CREDENTIALS));

        // Validate password
        if (!passwordEncoder.matches(loginRequest.getPassword(), user.getPassword())) {
            throw new IllegalArgumentException(MessageConstants.INVALID_CREDENTIALS);
        }

        // Generate JWT token
        Map<String, Object> claims = new HashMap<>();
        claims.put("userId", user.getId());
        claims.put("email", user.getEmail());
        claims.put("firstName", user.getFirstName());
        claims.put("lastName", user.getLastName());
        claims.put("companyId", user.getCompanyId());
        claims.put("workflows", user.getWorkflows());

        // Convert role to a list (even if only one role)
        String role = user.getRole().name();
        String token = jwtTokenUtil.generateToken(user.getUsername(), claims, Collections.singletonList(role));

        // Create response
        return new LoginResponse(
                token,
                user.getId(),
                user.getUsername(),
                user.getEmail(),
                user.getFirstName(),
                user.getLastName(),
                user.getRole().name(),
                user.getCompanyId(),
                user.getWorkflows()
        );
    }
}
