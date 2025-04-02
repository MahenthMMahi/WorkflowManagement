package com.puppa.tm.dto.user;

import com.puppa.tm.dto.area.AreaResponse;
import com.puppa.tm.dto.workflow.WorkflowResponse;
import lombok.Data;

import java.util.List;

@Data
public class ContextResponse {
    private Long userId;
    private String name;
    private String email;
    private String role;
    private List<WorkflowResponse> allowedWorkflows;

    public ContextResponse(final Long userId, final String name, final String email, final String role,
                           final List<WorkflowResponse> allowedWorkflows) {
        this.userId = userId;
        this.name = name;
        this.email = email;
        this.role = role;
        this.allowedWorkflows = allowedWorkflows;
    }
}

