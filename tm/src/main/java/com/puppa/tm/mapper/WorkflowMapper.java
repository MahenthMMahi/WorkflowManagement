package com.puppa.tm.mapper;

import com.puppa.tm.dto.workflow.AssociatedWorkflowResponse;
import com.puppa.tm.dto.workflow.WorkFlowStepResponse;
import com.puppa.tm.dto.workflow.WorkflowResponse;
import com.puppa.tm.entity.workflow.Workflow;
import com.puppa.tm.entity.workflow.WorkflowStep;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Component
public class WorkflowMapper {

    public WorkflowResponse toWorkflowResponse(Workflow workflow) {
        WorkflowResponse response = new WorkflowResponse();
        response.setId(workflow.getId());
        response.setName(workflow.getName());
        response.setCategoryIcon(workflow.getWorkflowIcon());
        response.setAutoAssignment(workflow.isAutoAssignment());
        response.setClubbedWithOtherWorkflows(workflow.isClubbedWithOtherWorkflows());
        response.setWorkflowSteps(toWorkflowStepResponses(workflow.getWorkflowSteps()));
        response.setAssociatedWorkflows(toAssociatedWorkflowResponses(workflow.getWorkflows()));

        return response;
    }

    public List<WorkFlowStepResponse> toWorkflowStepResponses(List<WorkflowStep> steps) {
        if (steps == null) return Collections.emptyList();
        
        return steps.stream()
                .filter(step -> !step.getIsDeleted())
                .map(this::toWorkflowStepResponse)
                .collect(Collectors.toList());
    }

    public WorkFlowStepResponse toWorkflowStepResponse(WorkflowStep step) {
        WorkFlowStepResponse response = new WorkFlowStepResponse();
        response.setId(step.getId());
        response.setName(step.getName());
        response.setStepIcon(step.getStepIcon());
        response.setEta(step.getEta());
        response.setNotificationAlertTime(step.getNotificationAlertTime());
        response.setSortOrder(step.getSortOrder());
        return response;
    }

    private List<AssociatedWorkflowResponse> toAssociatedWorkflowResponses(List<Workflow> workflows) {
        if (workflows == null) return Collections.emptyList();
        
        return workflows.stream()
                .filter(w -> !w.getIsDeleted())
                .map(w -> {
                    AssociatedWorkflowResponse aw = new AssociatedWorkflowResponse();
                    aw.setId(w.getId());
                    aw.setName(w.getName());
                    aw.setWorkflowIcon(w.getWorkflowIcon());
                    return aw;
                })
                .collect(Collectors.toList());
    }
}
