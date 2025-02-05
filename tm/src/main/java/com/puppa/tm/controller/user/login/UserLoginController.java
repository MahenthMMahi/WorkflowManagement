package com.puppa.tm.controller.user.login;

import com.puppa.tm.dto.common.ApiResponse;
import com.puppa.tm.dto.user.login.LoginRequest;
import com.puppa.tm.dto.user.login.LoginResponse;
import com.puppa.tm.service.user.login.UserLoginService;
import com.puppa.tm.utility.constants.MessageConstants;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class UserLoginController {

    private final UserLoginService userLoginService;

    @Autowired
    public UserLoginController(UserLoginService userLoginService) {
        this.userLoginService = userLoginService;
    }


    @PostMapping("{companyId}/login")
    public ResponseEntity<ApiResponse<LoginResponse>> login(@PathVariable final Long companyId,
                                                            @RequestBody final LoginRequest loginRequest) {
        try {
            // Authenticate the user and generate the token
            LoginResponse loginResponse = userLoginService.login(companyId, loginRequest);

            // Return a success response
            return new ResponseEntity<>(new ApiResponse<>(
                    true, MessageConstants.LOGIN_SUCCESS, loginResponse
            ), HttpStatus.OK);
        } catch (Exception e) {
            e.printStackTrace();

            // Return an error response
            return new ResponseEntity<>(new ApiResponse<>(
                    false, MessageConstants.LOGIN_FAILURE, null
            ), HttpStatus.UNAUTHORIZED);
        }
    }
}

