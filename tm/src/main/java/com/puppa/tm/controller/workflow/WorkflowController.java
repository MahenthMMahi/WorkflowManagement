package com.puppa.tm.controller.workflow;

import com.puppa.tm.dto.workflow.WorkflowRequest;
import com.puppa.tm.dto.common.ApiResponse;
import com.puppa.tm.dto.workflow.WorkflowResponse;
import com.puppa.tm.entity.workflow.Workflow;
import com.puppa.tm.security.SecureEndpoint;
import com.puppa.tm.service.workflow.WorkflowService;
import com.puppa.tm.utility.constants.MessageConstants;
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

    @SecureEndpoint(roles = {"ADMIN", "SUPERVISOR", "USER"})
    @GetMapping("/{companyId}/workflows")
    public ResponseEntity<ApiResponse<List<WorkflowResponse>>> getAllWorkflows(@PathVariable final Long companyId) {
        try {
            List<WorkflowResponse> workflows = workflowService.getAllWorkflowResponses(companyId);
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

    @SecureEndpoint(roles = {"ADMIN", "SUPERVISOR", "USER"})
    @GetMapping("/{companyId}/{id}")
    public ResponseEntity<ApiResponse<WorkflowResponse>> getWorkflowById(@PathVariable final Long companyId,
                                                                         @PathVariable final Long id) {
        try {
            return workflowService.getWorkflowResponseById(companyId, id)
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

    @SecureEndpoint(roles = {"ADMIN", "SUPERVISOR"})
    @PostMapping("/{companyId}/create")
    public ResponseEntity<ApiResponse<Workflow>> createWorkflow(@PathVariable final Long companyId,
                                                                @RequestBody final WorkflowRequest workflowRequest) {
        try {
            Workflow createdWorkflow = workflowService.createWorkflow(companyId, workflowRequest);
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

    @SecureEndpoint(roles = {"ADMIN", "SUPERVISOR"})
    @PutMapping("/{companyId}/{id}/update")
    public ResponseEntity<ApiResponse<Workflow>> updateWorkflow(@PathVariable final Long companyId,
                                                                @PathVariable final Long id,
                                                                @RequestBody final WorkflowRequest workflowRequest) {
        try {
            Workflow updatedWorkflow = workflowService.updateWorkflow(companyId, id, workflowRequest);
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

    @SecureEndpoint(roles = {"ADMIN"})
    @DeleteMapping("/{companyId}/{id}/delete")
    public ResponseEntity<ApiResponse<Workflow>> deleteWorkflow(@PathVariable final Long companyId,
                                                                @PathVariable final Long id) {
        try {
            Workflow deletedWorkflow = workflowService.deleteWorkflow(companyId, id);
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
