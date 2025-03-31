package com.puppa.tm.dto.workflow;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.PropertyNamingStrategies;
import com.fasterxml.jackson.databind.annotation.JsonNaming;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

@Data
@JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
public class WorkFlowStepRequest {
    private String stepName;
    private String stepIcon;
    private int eta; // Estimated Time of Arrival in minutes
    private int notificationAlertTime; // Timeout in minutes
    private int stepPosition;
    private JsonNode coOrdinates; // JSON object
}
