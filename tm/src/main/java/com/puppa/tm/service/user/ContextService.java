package com.puppa.tm.service.user;

import com.puppa.tm.dto.user.ContextResponse;
import com.puppa.tm.dto.workflow.WorkflowResponse;
import com.puppa.tm.entity.user.User;
import com.puppa.tm.service.area.AreaService;
import com.puppa.tm.service.workflow.WorkflowService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ContextService {
    @Autowired
    private AreaService areaService;
    @Autowired
    private WorkflowService workflowService;

    public ContextResponse getUserContext(User user) {

        // Fetch workflow details based on IDs stored in the user entity
        List<WorkflowResponse> allowedWorkflows = workflowService.getWorkflowsByIds(user.getWorkflows());

        return new ContextResponse(
                user.getId(),
                user.getUsername(),
                user.getEmail(),
                user.getRole().name(),
                allowedWorkflows
        );
    }
}

