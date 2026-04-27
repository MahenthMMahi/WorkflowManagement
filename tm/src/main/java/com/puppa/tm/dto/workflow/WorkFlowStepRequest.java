package com.puppa.tm.dto.workflow;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.PropertyNamingStrategies;
import com.fasterxml.jackson.databind.annotation.JsonNaming;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
@JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
public class WorkFlowStepRequest {
    @NotBlank(message = "Step name cannot be blank")
    private String name;
    private String stepIcon;
    private int eta; // Estimated Time of Arrival in minutes
    private int notificationAlertTime; // Timeout in minutes
    private Integer sortOrder; // Optional during insert, strictly tracked internally
    private JsonNode coOrdinates; // JSON object
}
