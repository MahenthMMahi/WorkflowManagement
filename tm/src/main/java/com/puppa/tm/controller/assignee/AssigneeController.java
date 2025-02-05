package com.puppa.tm.controller.assignee;

import com.puppa.tm.dto.assignee.AssigneeRequest;
import com.puppa.tm.dto.assignee.AssigneeResponse;
import com.puppa.tm.dto.common.ApiResponse;
import com.puppa.tm.security.SecureEndpoint;
import com.puppa.tm.service.assignee.AssigneeService;
import com.puppa.tm.utility.constants.MessageConstants;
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

    @SecureEndpoint(roles = {"ADMIN", "SUPERVISOR", "USER"})
    @GetMapping("/{companyId}/assignees")
    public ResponseEntity<ApiResponse<List<AssigneeResponse>>> getAllAssigneesByCompany(@PathVariable final Long companyId) {
        try {
            List<AssigneeResponse> assignees = assigneeService.getAllAssignees(companyId);
            return ResponseEntity.ok(new ApiResponse<>(true, MessageConstants.ASSIGNEE_FETCH_SUCCESS, assignees));
        } catch (Exception e) {
            e.printStackTrace();
            return new ResponseEntity<>(new ApiResponse<>(false, MessageConstants.ASSIGNEE_FETCH_FAILURE, null), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @SecureEndpoint(roles = {"ADMIN", "SUPERVISOR", "USER"})
    @GetMapping("/{companyId}/{id}")
    public ResponseEntity<ApiResponse<AssigneeResponse>> getAssigneeById(@PathVariable final Long companyId,
                                                                         @PathVariable final Long id) {
        try {
            return assigneeService.getAssigneeById(companyId, id)
                    .map(assignee -> ResponseEntity.ok(new ApiResponse<>(true, MessageConstants.ASSIGNEE_FOUND, assignee)))
                    .orElse(new ResponseEntity<>(new ApiResponse<>(false, MessageConstants.ASSIGNEE_NOT_FOUND, null), HttpStatus.NOT_FOUND));
        } catch (Exception e) {
            e.printStackTrace();
            return new ResponseEntity<>(new ApiResponse<>(false, MessageConstants.ERROR_OCCURRED, null), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @SecureEndpoint(roles = {"ADMIN", "SUPERVISOR"})
    @PostMapping("/{companyId}/create")
    public ResponseEntity<ApiResponse<AssigneeResponse>> createAssignee(@PathVariable final Long companyId,
                                                                        @RequestBody final AssigneeRequest assigneeRequest) {
        try {
            AssigneeResponse createdAssignee = assigneeService.createAssignee(companyId, assigneeRequest);
            return new ResponseEntity<>(new ApiResponse<>(true, MessageConstants.ASSIGNEE_CREATE_SUCCESS, createdAssignee), HttpStatus.CREATED);
        } catch (Exception e) {
            e.printStackTrace();
            return new ResponseEntity<>(new ApiResponse<>(false, MessageConstants.ASSIGNEE_CREATE_FAILURE, null), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @SecureEndpoint(roles = {"ADMIN", "SUPERVISOR"})
    @PutMapping("/{companyId}/{id}/update")
    public ResponseEntity<ApiResponse<AssigneeResponse>> updateAssignee(@PathVariable final Long companyId,
                                                                        @PathVariable final Long id,
                                                                        @RequestBody final AssigneeRequest assigneeRequest) {
        try {
            AssigneeResponse updatedAssignee = assigneeService.updateAssignee(companyId, id, assigneeRequest);
            return ResponseEntity.ok(new ApiResponse<>(true, MessageConstants.ASSIGNEE_UPDATE_SUCCESS, updatedAssignee));
        } catch (IllegalArgumentException e) {
            return new ResponseEntity<>(new ApiResponse<>(false, MessageConstants.ASSIGNEE_NOT_FOUND, null), HttpStatus.NOT_FOUND);
        } catch (Exception e) {
            e.printStackTrace();
            return new ResponseEntity<>(new ApiResponse<>(false, MessageConstants.ERROR_OCCURRED, null), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @SecureEndpoint(roles = {"ADMIN"})
    @DeleteMapping("/{companyId}/{id}/delete")
    public ResponseEntity<ApiResponse<AssigneeResponse>> deleteAssignee(@PathVariable final Long companyId,
                                                                        @PathVariable final Long id) {
        try {
            AssigneeResponse deletedAssignee = assigneeService.deleteAssignee(companyId, id);
            return ResponseEntity.ok(new ApiResponse<>(true, MessageConstants.ASSIGNEE_DELETE_SUCCESS, deletedAssignee));
        } catch (IllegalArgumentException e) {
            return new ResponseEntity<>(new ApiResponse<>(false, MessageConstants.ASSIGNEE_NOT_FOUND, null), HttpStatus.NOT_FOUND);
        } catch (Exception e) {
            e.printStackTrace();
            return new ResponseEntity<>(new ApiResponse<>(false, MessageConstants.ERROR_OCCURRED, null), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
}