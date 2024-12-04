package com.puppa.tm.service.user.login;

import com.puppa.tm.dto.user.login.LoginRequest;
import com.puppa.tm.dto.user.login.LoginResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

@Service
public interface UserLoginService {
    ResponseEntity<?> login (final LoginRequest loginRequest);
}
