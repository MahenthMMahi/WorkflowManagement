package com.puppa.tm.dto.workflow;

import lombok.Data;

@Data
public class WorkFlowStepResponse {
    private Long id;
    private String name;
    private String stepIcon;
    private int eta;
    private int notificationAlertTime;
    private int sortOrder;
}
