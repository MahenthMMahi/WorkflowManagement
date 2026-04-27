package com.puppa.tm.service.workflow.impl;

import com.puppa.tm.dto.workflow.*;
import com.puppa.tm.entity.company.Company;
import com.puppa.tm.entity.customField.FieldType;
import com.puppa.tm.entity.customField.Item;
import com.puppa.tm.entity.customField.Label;
import com.puppa.tm.entity.workflow.Workflow;
import com.puppa.tm.repository.company.CompanyRepository;
import com.puppa.tm.repository.customField.FieldTypeRepository;
import com.puppa.tm.repository.customField.ItemRepository;
import com.puppa.tm.repository.customField.LabelRepository;
import com.puppa.tm.repository.workflow.WorkflowRepository;
import com.puppa.tm.service.workflow.WorkflowService;
import com.puppa.tm.mapper.WorkflowMapper;
import com.puppa.tm.utility.common.Validator;
import com.puppa.tm.utility.constants.MessageConstants;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class WorkflowServiceImpl implements WorkflowService {

    private final WorkflowRepository workflowRepository;
    private final CompanyRepository companyRepository;
    private final LabelRepository labelRepository;
    private final ItemRepository itemRepository;
    private final FieldTypeRepository fieldTypeRepository;
    private final WorkflowMapper workflowMapper;

    @Autowired
    public WorkflowServiceImpl(final WorkflowRepository workflowRepository, final CompanyRepository companyRepository,
                           final LabelRepository labelRepository, final ItemRepository itemRepository,
                           final FieldTypeRepository fieldTypeRepository, final WorkflowMapper workflowMapper) {
        this.workflowRepository = workflowRepository;
        this.companyRepository = companyRepository;
        this.labelRepository = labelRepository;
        this.itemRepository = itemRepository;
        this.fieldTypeRepository = fieldTypeRepository;
        this.workflowMapper = workflowMapper;
    }

    @Override
    public List<WorkflowResponse> getAllWorkflowResponses(final Long companyId) {
        Validator.validateCompany(companyId);

        return workflowRepository.findByCompanyIdAndIsDeletedFalse(companyId)
                .stream()
                .map(w -> workflowMapper.toWorkflowResponse(w))
                .collect(Collectors.toList());
    }

    @Override
    public Optional<WorkflowResponse> getWorkflowResponseById(final Long companyId, final Long id) {
        Validator.validateCompany(companyId);

        return workflowRepository.findByIdAndCompanyIdAndIsDeletedFalse(id, companyId)
                .map(w -> workflowMapper.toWorkflowResponse(w));
    }



    @Override
    @Transactional
    public Workflow createWorkflow(final Long companyId, final WorkflowRequest workflowRequest) {
        Validator.validateCompany(companyId);

        List<Workflow> associatedCategories = workflowRequest.getAssociatedWorkflows() == null
                ? List.of()
                : workflowRepository.findAllById(workflowRequest.getAssociatedWorkflows());

        Company company = companyRepository.findById(companyId)
                .orElseThrow(() -> new IllegalArgumentException(MessageConstants.COMPANY_NOT_FOUND));

        Workflow workflow = new Workflow();
        workflow.setName(workflowRequest.getName());
        workflow.setWorkflowIcon(workflowRequest.getWorkflowIcon());
        workflow.setAutoAssignment(workflowRequest.isAutoAssignment());
        workflow.setCompany(company);
        workflow.setClubbedWithOtherWorkflows(workflowRequest.isClubbedWithOtherWorkflows());

        // Setup bidirectional mappings properly using helper method
        for (Workflow assoc : associatedCategories) {
            workflow.addAssociatedWorkflow(assoc);
        }

        Workflow savedWorkflow = workflowRepository.save(workflow);

        return savedWorkflow;
    }

    @Override
    @Transactional
    public Workflow updateWorkflow(final Long companyId, final Long id, final WorkflowRequest workflowRequest) {
        Validator.validateCompany(companyId);

        Workflow workflow = workflowRepository.findByIdAndCompanyIdAndIsDeletedFalse(id, companyId)
                .orElseThrow(() -> new IllegalArgumentException(MessageConstants.WORKFLOW_NOT_FOUND));

        Company company = companyRepository.findById(companyId)
                .orElseThrow(() -> new IllegalArgumentException(MessageConstants.COMPANY_NOT_FOUND));

        workflow.setName(workflowRequest.getName());
        workflow.setWorkflowIcon(workflowRequest.getWorkflowIcon());
        workflow.setAutoAssignment(workflowRequest.isAutoAssignment());
        workflow.setCompany(company);
        workflow.setClubbedWithOtherWorkflows(workflowRequest.isClubbedWithOtherWorkflows());

        List<Workflow> associatedCategories = workflowRequest.getAssociatedWorkflows() == null
                ? List.of()
                : workflowRepository.findAllById(workflowRequest.getAssociatedWorkflows());

        // Sync associated workflows cleanly
        workflow.getWorkflows().clear(); // Reset relations, bidirectional might require full iteration removal but for now clear usually works if cascading allows.
        // Actually, to be safe with bidirectional:
        List<Workflow> currentAssociations = new ArrayList<>(workflow.getWorkflows());
        for (Workflow assoc : currentAssociations) {
            workflow.removeAssociatedWorkflow(assoc);
        }
        for (Workflow assoc : associatedCategories) {
            workflow.addAssociatedWorkflow(assoc);
        }

        return workflowRepository.save(workflow);
    }

    @Override
    @Transactional
    public Workflow deleteWorkflow(final Long companyId, final Long id) {
        Validator.validateCompany(companyId);

        Workflow workflow = workflowRepository.findByIdAndCompanyIdAndIsDeletedFalse(id, companyId)
                .orElseThrow(() -> new IllegalArgumentException(MessageConstants.WORKFLOW_NOT_FOUND));

        workflow.setIsDeleted(true);
        return workflowRepository.save(workflow);
    }

    @Override
    public List<WorkflowResponse> getWorkflowsByIds(final List<Long> workflowIds) {
        if (workflowIds == null || workflowIds.isEmpty()) return Collections.emptyList();
        
        List<Workflow> workflows = workflowRepository.findAllById(workflowIds);
        return workflows.stream()
                .map(w -> workflowMapper.toWorkflowResponse(w))
                .collect(Collectors.toList());
    }
}
