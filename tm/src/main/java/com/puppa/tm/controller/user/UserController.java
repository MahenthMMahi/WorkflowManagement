package com.puppa.tm.controller.user;

import com.puppa.tm.dto.common.ApiResponse;
import com.puppa.tm.dto.user.UserCreateUpdateRequest;
import com.puppa.tm.entity.user.User;
import com.puppa.tm.security.SecureEndpoint;
import com.puppa.tm.service.user.UserService;
import com.puppa.tm.utility.common.AuthUtility;
import com.puppa.tm.utility.constants.MessageConstants;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/user")
public class UserController {
    private final UserService userService;
    private final AuthUtility authUtility;

    @Autowired
    public UserController(final UserService userService, final AuthUtility authUtility) {
        this.userService = userService;
        this.authUtility = authUtility;
    }
    @SecureEndpoint(roles = {"ADMIN", "SUPERVISOR"})
    @GetMapping("/{companyId}/users")
    public ResponseEntity<ApiResponse<List<User>>> getAllUsers(@PathVariable final Long companyId) {
        try {
            List<User> users = userService.getAllUsers(companyId);
            return ResponseEntity.ok(new ApiResponse<>(
                    true, MessageConstants.USER_FETCH_SUCCESS, users
            ));
        } catch (Exception e) {
            e.printStackTrace();
            return new ResponseEntity<>(new ApiResponse<>(
                    false, MessageConstants.USER_FETCH_FAILURE, null
            ), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @SecureEndpoint(roles = {"ADMIN", "SUPERVISOR", "USER"})
    @GetMapping("/{companyId}/{id}/get_user")
    public ResponseEntity<ApiResponse<User>> getUserById(@PathVariable final Long companyId,
                                                         @PathVariable final Long id) {
        try {
            return userService.getUserById(id, companyId)
                    .map(user -> ResponseEntity.ok(new ApiResponse<>(
                            true, MessageConstants.USER_FOUND, user
                    )))
                    .orElse(new ResponseEntity<>(new ApiResponse<>(
                            false, MessageConstants.USER_NOT_FOUND, null
                    ), HttpStatus.NOT_FOUND));
        } catch (Exception e) {
            e.printStackTrace();
            return new ResponseEntity<>(new ApiResponse<>(
                    false, MessageConstants.ERROR_OCCURRED, null
            ), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
//    @SecureEndpoint(roles = {"ADMIN", "SUPERVISOR"})
    @PostMapping("/{companyId}/create_user")
    public ResponseEntity<ApiResponse<User>> createUser(@PathVariable final Long companyId,
                                                        @RequestBody final UserCreateUpdateRequest createRequest) {
        try {
            User createdUser = userService.createUser(createRequest, companyId);
            return new ResponseEntity<>(new ApiResponse<>(
                    true, MessageConstants.USER_CREATE_SUCCESS, createdUser
            ), HttpStatus.CREATED);
        } catch (Exception e) {
            e.printStackTrace();
            return new ResponseEntity<>(new ApiResponse<>(
                    false, MessageConstants.USER_CREATE_FAILURE, null
            ), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
    @SecureEndpoint(roles = {"ADMIN", "SUPERVISOR"})
    @PutMapping("/{companyId}/{id}/update_user")
    public ResponseEntity<ApiResponse<User>> updateUser(@PathVariable final Long companyId,
                                                        @PathVariable final Long id,
                                                        @RequestBody final UserCreateUpdateRequest updateRequest) {
        try {
            User updatedUser = userService.updateUser(companyId, id, updateRequest);
            return ResponseEntity.ok(new ApiResponse<>(
                    true, MessageConstants.USER_UPDATE_SUCCESS, updatedUser
            ));
        } catch (IllegalArgumentException e) {
            return new ResponseEntity<>(new ApiResponse<>(
                    false, MessageConstants.USER_NOT_FOUND, null
            ), HttpStatus.NOT_FOUND);
        } catch (Exception e) {
            e.printStackTrace();
            return new ResponseEntity<>(new ApiResponse<>(
                    false, MessageConstants.ERROR_OCCURRED, null
            ), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
    @SecureEndpoint(roles = {"ADMIN"})
    @DeleteMapping("/{companyId}/{id}/delete_user")
    public ResponseEntity<ApiResponse<User>> deleteUser(@PathVariable final Long companyId,
                                                        @PathVariable final Long id) {
        try {
            User deletedUser = userService.deleteUser(companyId, id);
            return ResponseEntity.ok(new ApiResponse<>(
                    true, MessageConstants.USER_DELETE_SUCCESS, deletedUser
            ));
        } catch (IllegalArgumentException e) {
            return new ResponseEntity<>(new ApiResponse<>(
                    false, MessageConstants.USER_NOT_FOUND, null
            ), HttpStatus.NOT_FOUND);
        } catch (Exception e) {
            e.printStackTrace();
            return new ResponseEntity<>(new ApiResponse<>(
                    false, MessageConstants.ERROR_OCCURRED, null
            ), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
}
