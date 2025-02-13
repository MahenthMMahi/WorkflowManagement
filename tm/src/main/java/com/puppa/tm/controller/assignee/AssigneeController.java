package com.puppa.tm.controller.assignee;

import com.puppa.tm.dto.assignee.AssigneeRequest;
import com.puppa.tm.dto.assignee.AssigneeResponse;
import com.puppa.tm.dto.common.ApiResponse;
import com.puppa.tm.entity.user.User;
import com.puppa.tm.repository.user.UserRepository;
import com.puppa.tm.security.SecureEndpoint;
import com.puppa.tm.service.assignee.AssigneeService;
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
@RequestMapping("/assignee")
public class AssigneeController {

    private final AssigneeService assigneeService;

    @Autowired
    public AssigneeController(AssigneeService assigneeService) {
        this.assigneeService = assigneeService;
    }
    @Autowired
    private AuthUtility authUtility;
    @Autowired
    private UserRepository userRepository;

    @SecureEndpoint(roles = {RoleConstants.USER, RoleConstants.ADMIN, RoleConstants.SUPERVISOR})
    @GetMapping()
    public ResponseEntity<ApiResponse<List<AssigneeResponse>>> getAllAssigneesByCompany(final HttpServletRequest request) {
        try {
            Long userId = authUtility.extractUserIdFromToken(request);
            User user = userRepository.findById(userId)
                    .orElseThrow(() -> new IllegalArgumentException(MessageConstants.USER_NOT_FOUND));

            List<AssigneeResponse> assignees = assigneeService.getAllAssignees(user.getCompanyId());
            return ResponseEntity.ok(new ApiResponse<>(true, MessageConstants.ASSIGNEE_FETCH_SUCCESS, assignees));
        } catch (Exception e) {
            e.printStackTrace();
            return new ResponseEntity<>(new ApiResponse<>(false, MessageConstants.ASSIGNEE_FETCH_FAILURE, null), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @SecureEndpoint(roles = {RoleConstants.USER, RoleConstants.ADMIN, RoleConstants.SUPERVISOR})
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<AssigneeResponse>> getAssigneeById(final HttpServletRequest request,
                                                                         @PathVariable final Long id) {
        try {
            Long userId = authUtility.extractUserIdFromToken(request);
            User user = userRepository.findById(userId)
                    .orElseThrow(() -> new IllegalArgumentException(MessageConstants.USER_NOT_FOUND));

            return assigneeService.getAssigneeById(user.getCompanyId(), id)
                    .map(assignee -> ResponseEntity.ok(new ApiResponse<>(true, MessageConstants.ASSIGNEE_FOUND, assignee)))
                    .orElse(new ResponseEntity<>(new ApiResponse<>(false, MessageConstants.ASSIGNEE_NOT_FOUND, null), HttpStatus.NOT_FOUND));
        } catch (Exception e) {
            e.printStackTrace();
            return new ResponseEntity<>(new ApiResponse<>(false, MessageConstants.ERROR_OCCURRED, null), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @SecureEndpoint(roles = {RoleConstants.ADMIN, RoleConstants.SUPERVISOR})
    @PostMapping()
    public ResponseEntity<ApiResponse<AssigneeResponse>> createAssignee(final HttpServletRequest request,
                                                                        @RequestBody final AssigneeRequest assigneeRequest) {
        try {
            Long userId = authUtility.extractUserIdFromToken(request);
            User user = userRepository.findById(userId)
                    .orElseThrow(() -> new IllegalArgumentException(MessageConstants.USER_NOT_FOUND));

            AssigneeResponse createdAssignee = assigneeService.createAssignee(user.getCompanyId(), assigneeRequest);
            return new ResponseEntity<>(new ApiResponse<>(true, MessageConstants.ASSIGNEE_CREATE_SUCCESS, createdAssignee), HttpStatus.CREATED);
        } catch (Exception e) {
            e.printStackTrace();
            return new ResponseEntity<>(new ApiResponse<>(false, MessageConstants.ASSIGNEE_CREATE_FAILURE, null), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @SecureEndpoint(roles = {RoleConstants.ADMIN, RoleConstants.SUPERVISOR})
    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<AssigneeResponse>> updateAssignee(final HttpServletRequest request,
                                                                        @PathVariable final Long id,
                                                                        @RequestBody final AssigneeRequest assigneeRequest) {
        try {
            Long userId = authUtility.extractUserIdFromToken(request);
            User user = userRepository.findById(userId)
                    .orElseThrow(() -> new IllegalArgumentException(MessageConstants.USER_NOT_FOUND));

            AssigneeResponse updatedAssignee = assigneeService.updateAssignee(user.getCompanyId(), id, assigneeRequest);
            return ResponseEntity.ok(new ApiResponse<>(true, MessageConstants.ASSIGNEE_UPDATE_SUCCESS, updatedAssignee));
        } catch (IllegalArgumentException e) {
            return new ResponseEntity<>(new ApiResponse<>(false, MessageConstants.ASSIGNEE_NOT_FOUND, null), HttpStatus.NOT_FOUND);
        } catch (Exception e) {
            e.printStackTrace();
            return new ResponseEntity<>(new ApiResponse<>(false, MessageConstants.ERROR_OCCURRED, null), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @SecureEndpoint(roles = {RoleConstants.ADMIN})
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<AssigneeResponse>> deleteAssignee(final HttpServletRequest request,
                                                                        @PathVariable final Long id) {
        try {
            Long userId = authUtility.extractUserIdFromToken(request);
            User user = userRepository.findById(userId)
                    .orElseThrow(() -> new IllegalArgumentException(MessageConstants.USER_NOT_FOUND));

            AssigneeResponse deletedAssignee = assigneeService.deleteAssignee(user.getCompanyId(), id);
            return ResponseEntity.ok(new ApiResponse<>(true, MessageConstants.ASSIGNEE_DELETE_SUCCESS, deletedAssignee));
        } catch (IllegalArgumentException e) {
            return new ResponseEntity<>(new ApiResponse<>(false, MessageConstants.ASSIGNEE_NOT_FOUND, null), HttpStatus.NOT_FOUND);
        } catch (Exception e) {
            e.printStackTrace();
            return new ResponseEntity<>(new ApiResponse<>(false, MessageConstants.ERROR_OCCURRED, null), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
}