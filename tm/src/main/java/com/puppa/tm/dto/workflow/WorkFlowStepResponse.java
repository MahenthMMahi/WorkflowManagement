package com.puppa.tm.dto.workflow;

import com.fasterxml.jackson.databind.JsonNode;
import lombok.Data;

@Data
public class WorkFlowStepResponse {
    private Long id;
    private String stepName;
    private String stepIcon;
    private int eta;
    private int notificationAlertTime;
    private String stepPosition;
    private JsonNode coOrdinates;
}
