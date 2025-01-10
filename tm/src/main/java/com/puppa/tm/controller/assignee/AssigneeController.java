package com.puppa.tm.controller.assignee;

import com.puppa.tm.dto.common.ApiResponse;
import com.puppa.tm.dto.assignee.AssigneeRequest;
import com.puppa.tm.entity.assignee.Assignee;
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

    @GetMapping
    public ResponseEntity<ApiResponse<List<Assignee>>> getAllAssignees() {
        try {
            List<Assignee> assignees = assigneeService.getAllAssignees();
            return ResponseEntity.ok(new ApiResponse<>(
                    true, MessageConstants.ASSIGNEE_FETCH_SUCCESS, assignees
            ));
        } catch (Exception e) {
            e.printStackTrace();
            return new ResponseEntity<>(new ApiResponse<>(
                    false, MessageConstants.ASSIGNEE_FETCH_FAILURE, null
            ), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<Assignee>> getAssigneeById(@PathVariable final Long id) {
        try {
            return assigneeService.getAssigneeById(id)
                    .map(assignee -> ResponseEntity.ok(new ApiResponse<>(
                            true, MessageConstants.ASSIGNEE_FOUND, assignee
                    )))
                    .orElse(new ResponseEntity<>(new ApiResponse<>(
                            false, MessageConstants.ASSIGNEE_NOT_FOUND, null
                    ), HttpStatus.NOT_FOUND));
        } catch (Exception e) {
            e.printStackTrace();
            return new ResponseEntity<>(new ApiResponse<>(
                    false, MessageConstants.ERROR_OCCURRED, null
            ), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @PostMapping
    public ResponseEntity<ApiResponse<Assignee>> createAssignee(@RequestBody final AssigneeRequest assigneeRequest) {
        try {
            Assignee createdAssignee = assigneeService.createAssignee(assigneeRequest);
            return new ResponseEntity<>(new ApiResponse<>(
                    true, MessageConstants.ASSIGNEE_CREATE_SUCCESS, createdAssignee
            ), HttpStatus.CREATED);
        } catch (Exception e) {
            e.printStackTrace();
            return new ResponseEntity<>(new ApiResponse<>(
                    false, MessageConstants.ASSIGNEE_CREATE_FAILURE, null
            ), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<Assignee>> updateAssignee(@PathVariable final Long id,
                                                                @RequestBody final AssigneeRequest assigneeRequest) {
        try {
            Assignee updatedAssignee = assigneeService.updateAssignee(id, assigneeRequest);
            return ResponseEntity.ok(new ApiResponse<>(
                    true, MessageConstants.ASSIGNEE_UPDATE_SUCCESS, updatedAssignee
            ));
        } catch (IllegalArgumentException e) {
            return new ResponseEntity<>(new ApiResponse<>(
                    false, MessageConstants.ASSIGNEE_NOT_FOUND, null
            ), HttpStatus.NOT_FOUND);
        } catch (Exception e) {
            e.printStackTrace();
            return new ResponseEntity<>(new ApiResponse<>(
                    false, MessageConstants.ERROR_OCCURRED, null
            ), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Assignee>> deleteAssignee(@PathVariable final Long id) {
        try {
            Assignee deletedAssignee = assigneeService.deleteAssignee(id);
            return ResponseEntity.ok(new ApiResponse<>(
                    true, MessageConstants.ASSIGNEE_DELETE_SUCCESS, deletedAssignee
            ));
        } catch (IllegalArgumentException e) {
            return new ResponseEntity<>(new ApiResponse<>(
                    false, MessageConstants.ASSIGNEE_NOT_FOUND, null
            ), HttpStatus.NOT_FOUND);
        } catch (Exception e) {
            e.printStackTrace();
            return new ResponseEntity<>(new ApiResponse<>(
                    false, MessageConstants.ERROR_OCCURRED, null
            ), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
}
