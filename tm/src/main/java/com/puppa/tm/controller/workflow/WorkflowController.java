package com.puppa.tm.controller.workflow;

import com.puppa.tm.dto.workflow.WorkflowRequest;
import com.puppa.tm.dto.common.ApiResponse;
import com.puppa.tm.dto.workflow.WorkflowResponse;
import com.puppa.tm.entity.user.User;
import com.puppa.tm.entity.workflow.Workflow;
import com.puppa.tm.repository.user.UserRepository;
import com.puppa.tm.security.SecureEndpoint;
import com.puppa.tm.service.workflow.WorkflowService;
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
@RequestMapping("/workflow")
public class WorkflowController {
    private final WorkflowService workflowService;

    @Autowired
    public WorkflowController(WorkflowService workflowService) {
        this.workflowService = workflowService;
    }
    @Autowired
    private AuthUtility authUtility;
    @Autowired
    private UserRepository userRepository;

    @SecureEndpoint(roles = {RoleConstants.USER, RoleConstants.ADMIN, RoleConstants.SUPERVISOR})
    @GetMapping()
    public ResponseEntity<ApiResponse<List<WorkflowResponse>>> getAllWorkflows(final HttpServletRequest request) {
        try {
            Long userId = authUtility.extractUserIdFromToken(request);
            User user = userRepository.findById(userId)
                    .orElseThrow(() -> new IllegalArgumentException(MessageConstants.USER_NOT_FOUND));

            List<WorkflowResponse> workflows = workflowService.getAllWorkflowResponses(user.getCompanyId());
            return ResponseEntity.ok(new ApiResponse<>(
                    true, MessageConstants.WORKFLOW_FETCH_SUCCESS, workflows
            ));
        } catch (Exception e) {
            e.printStackTrace();
            return new ResponseEntity<>(new ApiResponse<>(
                    false, MessageConstants.WORKFLOW_FETCH_FAILURE, null
            ), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @SecureEndpoint(roles = {RoleConstants.USER, RoleConstants.ADMIN, RoleConstants.SUPERVISOR})
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<WorkflowResponse>> getWorkflowById(final HttpServletRequest request,
                                                                         @PathVariable final Long id) {
        try {
            Long userId = authUtility.extractUserIdFromToken(request);
            User user = userRepository.findById(userId)
                    .orElseThrow(() -> new IllegalArgumentException(MessageConstants.USER_NOT_FOUND));
            return workflowService.getWorkflowResponseById(user.getCompanyId(), id)
                    .map(workflow -> ResponseEntity.ok(new ApiResponse<>(
                            true, MessageConstants.WORKFLOW_FOUND, workflow
                    )))
                    .orElse(new ResponseEntity<>(new ApiResponse<>(
                            false, MessageConstants.WORKFLOW_NOT_FOUND, null
                    ), HttpStatus.NOT_FOUND));
        } catch (Exception e) {
            e.printStackTrace();
            return new ResponseEntity<>(new ApiResponse<>(
                    false, MessageConstants.ERROR_OCCURRED, null
            ), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @SecureEndpoint(roles = {RoleConstants.ADMIN, RoleConstants.SUPERVISOR})
    @PostMapping()
    public ResponseEntity<ApiResponse<Workflow>> createWorkflow(final HttpServletRequest request,
                                                                @RequestBody final WorkflowRequest workflowRequest) {
        try {
            Long userId = authUtility.extractUserIdFromToken(request);
            User user = userRepository.findById(userId)
                    .orElseThrow(() -> new IllegalArgumentException(MessageConstants.USER_NOT_FOUND));

            Workflow createdWorkflow = workflowService.createWorkflow(user.getCompanyId(), workflowRequest);
            return new ResponseEntity<>(new ApiResponse<>(
                    true, MessageConstants.WORKFLOW_CREATE_SUCCESS, createdWorkflow
            ), HttpStatus.CREATED);
        } catch (Exception e) {
            e.printStackTrace();
            return new ResponseEntity<>(new ApiResponse<>(
                    false, MessageConstants.WORKFLOW_CREATE_FAILURE, null
            ), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @SecureEndpoint(roles = {RoleConstants.ADMIN, RoleConstants.SUPERVISOR})
    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<Workflow>> updateWorkflow(final HttpServletRequest request,
                                                                @PathVariable final Long id,
                                                                @RequestBody final WorkflowRequest workflowRequest) {
        try {
            Long userId = authUtility.extractUserIdFromToken(request);
            User user = userRepository.findById(userId)
                    .orElseThrow(() -> new IllegalArgumentException(MessageConstants.USER_NOT_FOUND));

            Workflow updatedWorkflow = workflowService.updateWorkflow(user.getCompanyId(), id, workflowRequest);
            return ResponseEntity.ok(new ApiResponse<>(
                    true, MessageConstants.WORKFLOW_UPDATE_SUCCESS, updatedWorkflow
            ));
        } catch (IllegalArgumentException e) {
            return new ResponseEntity<>(new ApiResponse<>(
                    false, MessageConstants.WORKFLOW_NOT_FOUND, null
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
    public ResponseEntity<ApiResponse<Workflow>> deleteWorkflow(final HttpServletRequest request,
                                                                @PathVariable final Long id) {
        try {
            Long userId = authUtility.extractUserIdFromToken(request);
            User user = userRepository.findById(userId)
                    .orElseThrow(() -> new IllegalArgumentException(MessageConstants.USER_NOT_FOUND));

            Workflow deletedWorkflow = workflowService.deleteWorkflow(user.getCompanyId(), id);
            return ResponseEntity.ok(new ApiResponse<>(
                    true, MessageConstants.WORKFLOW_DELETE_SUCCESS, deletedWorkflow
            ));
        } catch (IllegalArgumentException e) {
            return new ResponseEntity<>(new ApiResponse<>(
                    false, MessageConstants.WORKFLOW_NOT_FOUND, null
            ), HttpStatus.NOT_FOUND);
        } catch (Exception e) {
            e.printStackTrace();
            return new ResponseEntity<>(new ApiResponse<>(
                    false, MessageConstants.ERROR_OCCURRED, null
            ), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
}
