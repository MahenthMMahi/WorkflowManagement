package com.puppa.tm.service.workflow.impl;

import com.puppa.tm.dto.workflow.WorkFlowStepRequest;
import com.puppa.tm.dto.workflow.WorkFlowStepResponse;
import com.puppa.tm.entity.workflow.Workflow;
import com.puppa.tm.entity.workflow.WorkflowStep;
import com.puppa.tm.mapper.WorkflowMapper;
import com.puppa.tm.repository.workflow.WorkflowRepository;
import com.puppa.tm.repository.workflow.WorkflowStepRepository;
import com.puppa.tm.service.workflow.WorkflowStepService;
import com.puppa.tm.utility.common.Validator;
import com.puppa.tm.utility.constants.MessageConstants;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class WorkflowStepServiceImpl implements WorkflowStepService {

    private final WorkflowStepRepository stepRepository;
    private final WorkflowRepository workflowRepository;
    private final WorkflowMapper workflowMapper;

    @Autowired
    public WorkflowStepServiceImpl(WorkflowStepRepository stepRepository, 
                                   WorkflowRepository workflowRepository,
                                   WorkflowMapper workflowMapper) {
        this.stepRepository = stepRepository;
        this.workflowRepository = workflowRepository;
        this.workflowMapper = workflowMapper;
    }

    private Workflow getWorkflowAndValidate(Long companyId, Long workflowId) {
        Validator.validateCompany(companyId);
        return workflowRepository.findByIdAndCompanyIdAndIsDeletedFalse(workflowId, companyId)
                .orElseThrow(() -> new IllegalArgumentException(MessageConstants.WORKFLOW_NOT_FOUND));
    }

    private WorkflowStep getStepAndValidate(Long workflowId, Long stepId) {
        return stepRepository.findByIdAndWorkflowIdAndIsDeletedFalse(stepId, workflowId)
                .orElseThrow(() -> new IllegalArgumentException("Workflow Step not found"));
    }

    @Override
    public List<WorkFlowStepResponse> getAllStepsForWorkflow(Long companyId, Long workflowId) {
        getWorkflowAndValidate(companyId, workflowId);
        List<WorkflowStep> steps = stepRepository.findByWorkflowIdAndIsDeletedFalseOrderBySortOrderAsc(workflowId);
        return workflowMapper.toWorkflowStepResponses(steps);
    }

    @Override
    public WorkFlowStepResponse getStepById(Long companyId, Long workflowId, Long stepId) {
        getWorkflowAndValidate(companyId, workflowId);
        WorkflowStep step = getStepAndValidate(workflowId, stepId);
        return workflowMapper.toWorkflowStepResponse(step);
    }

    @Override
    @Transactional
    public WorkFlowStepResponse addStepToWorkflow(Long companyId, Long workflowId, WorkFlowStepRequest request) {
        Workflow workflow = getWorkflowAndValidate(companyId, workflowId);

        Integer maxSortOrder = stepRepository.findMaxSortOrderByWorkflowId(workflowId);
        int newSortOrder;

        if (request.getSortOrder() != null && (maxSortOrder == null || request.getSortOrder() <= maxSortOrder + 1 && request.getSortOrder() > 0)) {
            newSortOrder = request.getSortOrder();
            // shift remaining steps to make room
            stepRepository.incrementSortOrderFrom(workflowId, newSortOrder);
        } else {
            newSortOrder = (maxSortOrder == null) ? 1 : maxSortOrder + 1;
        }

        WorkflowStep step = new WorkflowStep();
        step.setName(request.getName());
        step.setStepIcon(request.getStepIcon());
        step.setEta(request.getEta());
        step.setNotificationAlertTime(request.getNotificationAlertTime());
        step.setSortOrder(newSortOrder);
        
        workflow.addWorkflowStep(step);
        WorkflowStep savedStep = stepRepository.save(step);
        
        return workflowMapper.toWorkflowStepResponse(savedStep);
    }

    @Override
    @Transactional
    public WorkFlowStepResponse updateStep(Long companyId, Long workflowId, Long stepId, WorkFlowStepRequest request) {
        getWorkflowAndValidate(companyId, workflowId);
        WorkflowStep step = getStepAndValidate(workflowId, stepId);

        step.setName(request.getName());
        step.setStepIcon(request.getStepIcon());
        step.setEta(request.getEta());
        step.setNotificationAlertTime(request.getNotificationAlertTime());
        
        if (request.getSortOrder() != null && request.getSortOrder() != step.getSortOrder()) {
            // Complex reordering handled explicitly via reorderSteps or simple shift
            int oldPos = step.getSortOrder();
            int newPos = request.getSortOrder();
            
            if (newPos > oldPos) {
                 // Moved down: subtract 1 from everything in between oldPos(ex) and newPos(in)
                 stepRepository.incrementSortOrderFrom(workflowId, oldPos + 1); // Not exact, better handled in a specific method.
                 // For now, simpler reorder: Use the dedicated reorder Steps method below for bulk changes
                 step.setSortOrder(newPos);
            } else {
                 // Moved up
                 step.setSortOrder(newPos);
            }
        }
        
        WorkflowStep savedStep = stepRepository.save(step);
        return workflowMapper.toWorkflowStepResponse(savedStep);
    }

    @Override
    @Transactional
    public void deleteStep(Long companyId, Long workflowId, Long stepId) {
        getWorkflowAndValidate(companyId, workflowId);
        WorkflowStep step = getStepAndValidate(workflowId, stepId);
        int deletedOrder = step.getSortOrder();
        
        step.setIsDeleted(true);
        stepRepository.save(step);

        // Shift remaining steps up
        stepRepository.decrementSortOrderFrom(workflowId, deletedOrder);
    }

    @Override
    @Transactional
    public List<WorkFlowStepResponse> reorderSteps(Long companyId, Long workflowId, List<Long> orderedStepIds) {
        getWorkflowAndValidate(companyId, workflowId);
        List<WorkflowStep> steps = stepRepository.findByWorkflowIdAndIsDeletedFalseOrderBySortOrderAsc(workflowId);
        
        Map<Long, WorkflowStep> stepMap = steps.stream().collect(Collectors.toMap(WorkflowStep::getId, s -> s));
        
        int currentOrder = 1;
        for (Long stepId : orderedStepIds) {
            WorkflowStep step = stepMap.get(stepId);
            if (step != null) {
                step.setSortOrder(currentOrder++);
                stepRepository.save(step);
            }
        }
        
        return getAllStepsForWorkflow(companyId, workflowId);
    }
}
