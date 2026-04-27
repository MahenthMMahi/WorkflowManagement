package com.puppa.tm.service.workflow;

import com.puppa.tm.dto.workflow.WorkFlowStepRequest;
import com.puppa.tm.dto.workflow.WorkFlowStepResponse;

import java.util.List;

public interface WorkflowStepService {

    List<WorkFlowStepResponse> getAllStepsForWorkflow(Long companyId, Long workflowId);

    WorkFlowStepResponse getStepById(Long companyId, Long workflowId, Long stepId);

    WorkFlowStepResponse addStepToWorkflow(Long companyId, Long workflowId, WorkFlowStepRequest request);

    WorkFlowStepResponse updateStep(Long companyId, Long workflowId, Long stepId, WorkFlowStepRequest request);

    void deleteStep(Long companyId, Long workflowId, Long stepId);

    List<WorkFlowStepResponse> reorderSteps(Long companyId, Long workflowId, List<Long> orderedStepIds);
}
