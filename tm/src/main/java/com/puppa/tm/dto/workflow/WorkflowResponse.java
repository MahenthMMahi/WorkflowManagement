package com.puppa.tm.dto.workflow;

import com.fasterxml.jackson.databind.JsonNode;
import lombok.Data;
import java.util.List;

@Data
public class WorkflowResponse {
    private Long id;
    private String name;
    private String categoryIcon;
    private boolean autoAssignment;
    private boolean clubbedWithOtherWorkflows;
    private List<WorkFlowStepResponse> workflowSteps;
    private List<AssociatedWorkflowResponse> associatedWorkflows;
    private JsonNode nodeStructure;
    private JsonNode nodePositions;
    private List<CustomFieldResponse> customFields;

}
