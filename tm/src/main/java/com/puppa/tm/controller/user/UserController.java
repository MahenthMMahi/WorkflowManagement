package com.puppa.tm.controller.user;

import com.puppa.tm.dto.user.UserCreateUpdateRequest;
import com.puppa.tm.entity.user.User;
import com.puppa.tm.service.user.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/user/")
public class UserController {
    private final UserService userService;

    @Autowired
    public UserController(UserService userService) {
        this.userService = userService;
    }

    @PostMapping
    public ResponseEntity<User> createUser(@RequestBody final UserCreateUpdateRequest createRequest) {
        ResponseEntity<User> responseEntity;
        try {
            User createdUser = userService.createUser(createRequest);
            responseEntity = new ResponseEntity<>(createdUser, HttpStatus.CREATED);
        } catch (Exception e) {
            e.printStackTrace();
            responseEntity = new ResponseEntity<>(null, HttpStatus.INTERNAL_SERVER_ERROR);
        }
        return responseEntity;
    }
}
