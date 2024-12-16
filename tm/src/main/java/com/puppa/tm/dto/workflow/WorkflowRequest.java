package com.puppa.tm.dto.workflow;

import com.fasterxml.jackson.databind.PropertyNamingStrategies;
import com.fasterxml.jackson.databind.annotation.JsonNaming;
import lombok.Data;

import java.util.List;

@Data
@JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
public class WorkflowRequest {
    private String name;
    private String workflowIcon;
    private boolean autoAssignment;
    private boolean isClubbedWithOtherWorkflows;
    private List<Long> associatedWorkflows;
    private List<WorkFlowStepRequest> stepRequests;}
