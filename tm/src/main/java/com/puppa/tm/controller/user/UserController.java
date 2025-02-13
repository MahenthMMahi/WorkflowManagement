package com.puppa.tm.controller.user;

import com.puppa.tm.dto.common.ApiResponse;
import com.puppa.tm.dto.user.UserCreateUpdateRequest;
import com.puppa.tm.entity.user.User;
import com.puppa.tm.repository.user.UserRepository;
import com.puppa.tm.security.SecureEndpoint;
import com.puppa.tm.service.user.UserService;
import com.puppa.tm.utility.common.AuthUtility;
import com.puppa.tm.utility.constants.MessageConstants;
import com.puppa.tm.utility.constants.RoleConstants;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/user")
public class UserController {
    private final UserService userService;
    @Autowired
    public UserController(final UserService userService) {
        this.userService = userService;
    }

    @Autowired
    private AuthUtility authUtility;
    @Autowired
    private UserRepository userRepository;
    @SecureEndpoint(roles = {RoleConstants.USER, RoleConstants.ADMIN, RoleConstants.SUPERVISOR})
    @GetMapping()
    public ResponseEntity<ApiResponse<List<User>>> getAllUsers(final HttpServletRequest request) {
        try {
            Long userId = authUtility.extractUserIdFromToken(request);
            User user = userRepository.findById(userId)
                    .orElseThrow(() -> new IllegalArgumentException(MessageConstants.USER_NOT_FOUND));


            List<User> users = userService.getAllUsers(user.getCompanyId());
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

    @SecureEndpoint(roles = {RoleConstants.USER, RoleConstants.ADMIN, RoleConstants.SUPERVISOR})
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<User>> getUserById(final HttpServletRequest request,
                                                         @PathVariable final Long id) {
        try {
            Long userId = authUtility.extractUserIdFromToken(request);
            User authUser = userRepository.findById(userId)
                    .orElseThrow(() -> new IllegalArgumentException(MessageConstants.USER_NOT_FOUND));


            return userService.getUserById(id, authUser.getCompanyId())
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
//    @SecureEndpoint(roles = {RoleConstants.ADMIN, RoleConstants.SUPERVISOR})
    @PostMapping("/{companyId}")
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
    @SecureEndpoint(roles = {RoleConstants.ADMIN, RoleConstants.SUPERVISOR})
    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<User>> updateUser(final HttpServletRequest request,
                                                        @PathVariable final Long id,
                                                        @RequestBody final UserCreateUpdateRequest updateRequest) {
        try {
            Long userId = authUtility.extractUserIdFromToken(request);
            User user = userRepository.findById(userId)
                    .orElseThrow(() -> new IllegalArgumentException(MessageConstants.USER_NOT_FOUND));


            User updatedUser = userService.updateUser(user.getCompanyId(), id, updateRequest);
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
    @SecureEndpoint(roles = {RoleConstants.ADMIN})
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<User>> deleteUser(final HttpServletRequest request,
                                                        @PathVariable final Long id) {
        try {
            Long userId = authUtility.extractUserIdFromToken(request);
            User user = userRepository.findById(userId)
                    .orElseThrow(() -> new IllegalArgumentException(MessageConstants.USER_NOT_FOUND));

            User deletedUser = userService.deleteUser(user.getCompanyId(), id);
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
