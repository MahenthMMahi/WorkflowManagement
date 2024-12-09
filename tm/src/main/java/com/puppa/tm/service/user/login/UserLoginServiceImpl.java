package com.puppa.tm.service.user.login;

import com.puppa.tm.auth.TokenConfiguration;
import com.puppa.tm.dto.user.login.LoginRequest;
import com.puppa.tm.dto.user.login.LoginResponse;
import com.puppa.tm.entity.user.User;
import com.puppa.tm.repository.user.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.bcrypt.BCrypt;
import org.springframework.stereotype.Service;

@Service
public class UserLoginServiceImpl implements UserLoginService {
    @Autowired
    private UserRepository userRepository;

    @Autowired
    private TokenConfiguration tokenConfiguration;

    @Override
    public ResponseEntity<?> login(final LoginRequest loginRequest) {
        final User user = userRepository.findByUsername(loginRequest.getUsername());
        if (user == null || !BCrypt.checkpw(loginRequest.getPassword(), user.getPassword())) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body("Invalid credentials");
        }
        final String token = tokenConfiguration.generateToken(user.getUsername());

        return ResponseEntity.ok(new LoginResponse(user.getUsername(), token));
    }
}
