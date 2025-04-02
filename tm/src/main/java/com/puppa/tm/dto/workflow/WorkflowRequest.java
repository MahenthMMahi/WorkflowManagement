package com.puppa.tm.dto.workflow;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.PropertyNamingStrategies;
import com.fasterxml.jackson.databind.annotation.JsonNaming;
import lombok.Data;

import java.util.List;
import java.util.Map;

@Data
@JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
public class WorkflowRequest {
    private String name;
    private String workflowIcon;
    private boolean autoAssignment;
    private boolean isClubbedWithOtherWorkflows;
    private List<Long> associatedWorkflows;
    private List<WorkFlowStepRequest> stepRequests;
    private Map<Integer, List<WorkFlowCustomFieldLabel>> customFields;
    private JsonNode nodeStructure;
    private JsonNode nodePositions;
}
