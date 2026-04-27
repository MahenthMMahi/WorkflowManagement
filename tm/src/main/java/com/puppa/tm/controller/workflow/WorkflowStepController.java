package com.puppa.tm.controller.workflow;

import com.puppa.tm.dto.workflow.WorkFlowStepRequest;
import com.puppa.tm.dto.common.ApiResponse;
import com.puppa.tm.dto.workflow.WorkFlowStepResponse;
import com.puppa.tm.entity.user.User;
import com.puppa.tm.repository.user.UserRepository;
import com.puppa.tm.security.SecureEndpoint;
import com.puppa.tm.service.workflow.WorkflowStepService;
import com.puppa.tm.utility.common.AuthUtility;
import com.puppa.tm.utility.constants.MessageConstants;
import com.puppa.tm.utility.constants.RoleConstants;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/workflow/{workflowId}/step")
public class WorkflowStepController {

    private final WorkflowStepService workflowStepService;
    private final AuthUtility authUtility;
    private final UserRepository userRepository;

    @Autowired
    public WorkflowStepController(WorkflowStepService workflowStepService, AuthUtility authUtility, UserRepository userRepository) {
        this.workflowStepService = workflowStepService;
        this.authUtility = authUtility;
        this.userRepository = userRepository;
    }

    private User getAuthenticatedUser(HttpServletRequest request) {
        Long userId = authUtility.extractUserIdFromToken(request);
        return userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException(MessageConstants.USER_NOT_FOUND));
    }

    @SecureEndpoint(roles = {RoleConstants.USER, RoleConstants.ADMIN, RoleConstants.SUPERVISOR})
    @GetMapping()
    public ResponseEntity<ApiResponse<List<WorkFlowStepResponse>>> getAllStepsForWorkflow(
            final HttpServletRequest request,
            @PathVariable final Long workflowId) {
        try {
            User user = getAuthenticatedUser(request);
            List<WorkFlowStepResponse> steps = workflowStepService.getAllStepsForWorkflow(user.getCompanyId(), workflowId);
            return ResponseEntity.ok(new ApiResponse<>(true, "Steps fetched successfully", steps));
        } catch (Exception e) {
            e.printStackTrace();
            return new ResponseEntity<>(new ApiResponse<>(false, MessageConstants.ERROR_OCCURRED, null), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @SecureEndpoint(roles = {RoleConstants.USER, RoleConstants.ADMIN, RoleConstants.SUPERVISOR})
    @GetMapping("/{stepId}")
    public ResponseEntity<ApiResponse<WorkFlowStepResponse>> getStepById(
            final HttpServletRequest request,
            @PathVariable final Long workflowId,
            @PathVariable final Long stepId) {
        try {
            User user = getAuthenticatedUser(request);
            WorkFlowStepResponse step = workflowStepService.getStepById(user.getCompanyId(), workflowId, stepId);
            return ResponseEntity.ok(new ApiResponse<>(true, "Step found", step));
        } catch (IllegalArgumentException e) {
            return new ResponseEntity<>(new ApiResponse<>(false, e.getMessage(), null), HttpStatus.NOT_FOUND);
        } catch (Exception e) {
            e.printStackTrace();
            return new ResponseEntity<>(new ApiResponse<>(false, MessageConstants.ERROR_OCCURRED, null), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @SecureEndpoint(roles = {RoleConstants.ADMIN, RoleConstants.SUPERVISOR})
    @PostMapping()
    public ResponseEntity<ApiResponse<WorkFlowStepResponse>> addStepToWorkflow(
            final HttpServletRequest request,
            @PathVariable final Long workflowId,
            @Valid @RequestBody final WorkFlowStepRequest stepRequest) {
        try {
            User user = getAuthenticatedUser(request);
            WorkFlowStepResponse step = workflowStepService.addStepToWorkflow(user.getCompanyId(), workflowId, stepRequest);
            return new ResponseEntity<>(new ApiResponse<>(true, "Step added successfully", step), HttpStatus.CREATED);
        } catch (Exception e) {
            e.printStackTrace();
            return new ResponseEntity<>(new ApiResponse<>(false, MessageConstants.ERROR_OCCURRED, null), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @SecureEndpoint(roles = {RoleConstants.ADMIN, RoleConstants.SUPERVISOR})
    @PutMapping("/{stepId}")
    public ResponseEntity<ApiResponse<WorkFlowStepResponse>> updateStep(
            final HttpServletRequest request,
            @PathVariable final Long workflowId,
            @PathVariable final Long stepId,
            @Valid @RequestBody final WorkFlowStepRequest stepRequest) {
        try {
            User user = getAuthenticatedUser(request);
            WorkFlowStepResponse step = workflowStepService.updateStep(user.getCompanyId(), workflowId, stepId, stepRequest);
            return ResponseEntity.ok(new ApiResponse<>(true, "Step updated successfully", step));
        } catch (IllegalArgumentException e) {
            return new ResponseEntity<>(new ApiResponse<>(false, e.getMessage(), null), HttpStatus.NOT_FOUND);
        } catch (Exception e) {
            e.printStackTrace();
            return new ResponseEntity<>(new ApiResponse<>(false, MessageConstants.ERROR_OCCURRED, null), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @SecureEndpoint(roles = {RoleConstants.ADMIN})
    @DeleteMapping("/{stepId}")
    public ResponseEntity<ApiResponse<Void>> deleteStep(
            final HttpServletRequest request,
            @PathVariable final Long workflowId,
            @PathVariable final Long stepId) {
        try {
            User user = getAuthenticatedUser(request);
            workflowStepService.deleteStep(user.getCompanyId(), workflowId, stepId);
            return ResponseEntity.ok(new ApiResponse<>(true, "Step deleted successfully", null));
        } catch (IllegalArgumentException e) {
            return new ResponseEntity<>(new ApiResponse<>(false, e.getMessage(), null), HttpStatus.NOT_FOUND);
        } catch (Exception e) {
            e.printStackTrace();
            return new ResponseEntity<>(new ApiResponse<>(false, MessageConstants.ERROR_OCCURRED, null), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @SecureEndpoint(roles = {RoleConstants.ADMIN, RoleConstants.SUPERVISOR})
    @PutMapping("/reorder")
    public ResponseEntity<ApiResponse<List<WorkFlowStepResponse>>> reorderSteps(
            final HttpServletRequest request,
            @PathVariable final Long workflowId,
            @RequestBody final List<Long> orderedStepIds) {
        try {
            User user = getAuthenticatedUser(request);
            List<WorkFlowStepResponse> steps = workflowStepService.reorderSteps(user.getCompanyId(), workflowId, orderedStepIds);
            return ResponseEntity.ok(new ApiResponse<>(true, "Steps reordered successfully", steps));
        } catch (Exception e) {
            e.printStackTrace();
            return new ResponseEntity<>(new ApiResponse<>(false, MessageConstants.ERROR_OCCURRED, null), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
}
