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
    @Pattern(regexp = "^(initial|middle|final)$", message = "Step position must be 'initial', 'middle', or 'final'")
    private String stepPosition; // Indicates the step position: "initial", "middle", or "final"
    private JsonNode coOrdinates; // JSON object
}
