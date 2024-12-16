package com.puppa.tm.controller.workflow;

import com.puppa.tm.dto.workflow.WorkflowResponse;
import com.puppa.tm.dto.common.ApiResponse;
import com.puppa.tm.dto.workflow.WorkflowRequest;
import com.puppa.tm.entity.workflow.Workflow;
import com.puppa.tm.service.workflow.WorkflowService;
import com.puppa.tm.utility.constants.MessageConstants;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/workflow")
public class WorkflowController {
    private final WorkflowService workflowService;

    @Autowired
    public WorkflowController(WorkflowService workflowService) {
        this.workflowService = workflowService;
    }

    // Get all workflows
    @GetMapping
    public ResponseEntity<ApiResponse<List<WorkflowResponse>>> getAllWorkflows() {
        try {
            List<WorkflowResponse> workflows = workflowService.getAllWorkflowResponses();
            return ResponseEntity.ok(new ApiResponse<>(
                    true, MessageConstants.WORKFLOW_FETCH_SUCCESS, workflows
            ));
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ApiResponse<>(false, MessageConstants.WORKFLOW_FETCH_FAILURE, null));
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<WorkflowResponse>> getWorkflowById(@PathVariable final Long id) {
        try {
            return workflowService.getWorkflowResponseById(id)
                    .map(workflowResponse -> ResponseEntity.ok(new ApiResponse<>(
                            true, MessageConstants.WORKFLOW_FOUND, workflowResponse
                    )))
                    .orElse(ResponseEntity.status(HttpStatus.NOT_FOUND)
                            .body(new ApiResponse<>(false, MessageConstants.WORKFLOW_NOT_FOUND, null)));
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ApiResponse<>(false, MessageConstants.ERROR_OCCURRED, null));
        }
    }



    @PostMapping
    public ResponseEntity<ApiResponse<Workflow>> createWorkflow(@RequestBody final WorkflowRequest workflowRequest) {
        try {
            Workflow createdWorkflow = workflowService.createWorkflow(workflowRequest);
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

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<Workflow>> updateWorkflow(@PathVariable final Long id,
                                                                @RequestBody final WorkflowRequest workflowRequest) {
        try {
            Workflow updatedWorkflow = workflowService.updateWorkflow(id, workflowRequest);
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

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Workflow>> deleteWorkflow(@PathVariable final Long id) {
        try {
            Workflow deletedWorkflow = workflowService.deleteWorkflow(id);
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
