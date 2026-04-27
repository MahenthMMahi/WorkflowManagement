package com.puppa.tm.service.workflow;

import com.puppa.tm.dto.workflow.WorkflowRequest;
import com.puppa.tm.dto.workflow.WorkflowResponse;
import com.puppa.tm.entity.workflow.Workflow;

import java.util.List;
import java.util.Optional;

public interface WorkflowService {

    List<WorkflowResponse> getAllWorkflowResponses(Long companyId);

    Optional<WorkflowResponse> getWorkflowResponseById(Long companyId, Long id);

    Workflow createWorkflow(Long companyId, WorkflowRequest workflowRequest);

    Workflow updateWorkflow(Long companyId, Long id, WorkflowRequest workflowRequest);

    Workflow deleteWorkflow(Long companyId, Long id);

    List<WorkflowResponse> getWorkflowsByIds(List<Long> workflowIds);
}