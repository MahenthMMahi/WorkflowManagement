package com.puppa.tm.service.workflow;

import com.puppa.tm.dto.workflow.*;
import com.puppa.tm.entity.company.Company;
import com.puppa.tm.entity.customField.FieldType;
import com.puppa.tm.entity.customField.Item;
import com.puppa.tm.entity.customField.Label;
import com.puppa.tm.entity.workflow.Workflow;
import com.puppa.tm.entity.workflow.WorkflowStep;
import com.puppa.tm.repository.company.CompanyRepository;
import com.puppa.tm.repository.customField.FieldTypeRepository;
import com.puppa.tm.repository.customField.ItemRepository;
import com.puppa.tm.repository.customField.LabelRepository;
import com.puppa.tm.repository.workflow.WorkflowRepository;
import com.puppa.tm.utility.common.Validator;
import com.puppa.tm.utility.constants.MessageConstants;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class WorkflowService {

    private final WorkflowRepository workflowRepository;
    private final CompanyRepository companyRepository;
    private final LabelRepository labelRepository;
    private final ItemRepository itemRepository;
    private final FieldTypeRepository fieldTypeRepository;

    @Autowired
    public WorkflowService(final WorkflowRepository workflowRepository, final CompanyRepository companyRepository,
                           final LabelRepository labelRepository, final ItemRepository itemRepository,
                           final FieldTypeRepository fieldTypeRepository) {
        this.workflowRepository = workflowRepository;
        this.companyRepository = companyRepository;
        this.labelRepository = labelRepository;
        this.itemRepository = itemRepository;
        this.fieldTypeRepository = fieldTypeRepository;
    }

    // Retrieve all workflows (only non-deleted ones)
    public List<WorkflowResponse> getAllWorkflowResponses(final Long companyId) {
        // Validate the company
        Validator.validateCompany(companyId);

        return workflowRepository.findByCompanyIdAndIsDeletedFalse(companyId) // Ensure only non-deleted workflows are fetched
                .stream()
                .map(this::mapToWorkflowResponse)
                .collect(Collectors.toList());
    }

    // Retrieve a single workflow by ID (only if not deleted)
    public Optional<WorkflowResponse> getWorkflowResponseById(final Long companyId, final Long id) {
        // Validate the company
        Validator.validateCompany(companyId);

        return workflowRepository.findByIdAndCompanyIdAndIsDeletedFalse(id, companyId) // Fetch non-deleted workflow by ID
                .map(this::mapToWorkflowResponse);
    }

    // Convert Workflow entity to WorkflowResponse DTO
    private WorkflowResponse mapToWorkflowResponse(final Workflow workflow) {
        WorkflowResponse response = new WorkflowResponse();
        response.setId(workflow.getId());
        response.setName(workflow.getName());
        response.setCategoryIcon(workflow.getWorkflowIcon());
        response.setAutoAssignment(workflow.isAutoAssignment());
        response.setClubbedWithOtherWorkflows(workflow.isClubbedWithOtherWorkflows());
        response.setWorkflowSteps(mapToWorkflowStepResponses(workflow.getWorkflowSteps()));
        response.setAssociatedWorkflows(mapToAssociatedWorkflowResponses(workflow.getWorkflows()));
        response.setNodeStructure(workflow.getNodeStructure());
        response.setNodePositions(workflow.getNodePositions());

        // Get all items for this workflow
        List<Item> workflowItems = itemRepository.findByWorkflowId(workflow.getId());

        // Group items by their label
        Map<Label, List<Item>> itemsByLabel = workflowItems.stream()
                .collect(Collectors.groupingBy(Item::getLabel));

        // Convert to CustomFieldResponse list
        List<CustomFieldResponse> customFields = itemsByLabel.entrySet().stream()
                .map(entry -> {
                    Label label = entry.getKey();
                    List<Item> items = entry.getValue();

                    CustomFieldResponse customFieldResponse = new CustomFieldResponse();
                    customFieldResponse.setLabel(label.getName());
                    customFieldResponse.setFieldType(label.getFieldType().getName());
                    customFieldResponse.setItems(
                            items.stream()
                                    .map(Item::getValue)
                                    .collect(Collectors.toList())
                    );
                    return customFieldResponse;
                })
                .collect(Collectors.toList());

        response.setCustomFields(customFields);
        return response;
    }

    // Map a list of WorkflowStep entities to WorkflowStepResponse DTOs
    private List<WorkFlowStepResponse> mapToWorkflowStepResponses(final List<WorkflowStep> steps) {
        if (steps == null) {
            return Collections.emptyList();
        }
        return steps.stream()
                .map(step -> {
                    WorkFlowStepResponse stepResponse = new WorkFlowStepResponse();
                    stepResponse.setId(step.getId());
                    stepResponse.setStepName(step.getStepName());
                    stepResponse.setStepIcon(step.getStepIcon());
                    stepResponse.setEta(step.getEta());
                    stepResponse.setNotificationAlertTime(step.getNotificationAlertTime());
                    stepResponse.setStepPosition(step.getStepPosition());
                    return stepResponse;
                })
                .collect(Collectors.toList());
    }

    // Map a list of associated Workflow entities to AssociatedWorkflowResponse DTOs
    private List<AssociatedWorkflowResponse> mapToAssociatedWorkflowResponses(final List<Workflow> workflows) {
        if (workflows == null) {
            return Collections.emptyList();
        }
        return workflows.stream()
                .filter(workflow -> !workflow.getIsDeleted())
                .map(associatedWorkflow -> {
                    AssociatedWorkflowResponse associatedResponse = new AssociatedWorkflowResponse();
                    associatedResponse.setId(associatedWorkflow.getId());
                    associatedResponse.setName(associatedWorkflow.getName());
                    associatedResponse.setWorkflowIcon(associatedWorkflow.getWorkflowIcon());
                    return associatedResponse;
                })
                .collect(Collectors.toList());
    }

    // Method for mutual association with the associated workflows
    @Transactional
    public void updateMutualAssociations(final Workflow workflow, final List<Workflow> workflows) {
        // Add mutual associations
        for (Workflow associatedWorkflow : workflows) {
            // Add the current workflow to the associated workflow's associatedWorkflows
            if (!associatedWorkflow.getWorkflows().contains(workflow)) {
                associatedWorkflow.getWorkflows().add(workflow);
            }

            // Add the associated workflow to the current workflow's associatedWorkflows
            if (!workflow.getWorkflows().contains(associatedWorkflow)) {
                workflow.getWorkflows().add(associatedWorkflow);
            }

            // Save the updated associated workflow
            workflowRepository.save(associatedWorkflow);
        }

        // Save the updated current workflow
        workflowRepository.save(workflow);
    }

    /**
     * Insert custom fields
     * @param customFields
     * @param workflow
     */
    @Transactional
    public void insertCustomFields(final Map<Integer, List<WorkFlowCustomFieldLabel>> customFields,
                                   final Workflow workflow) {
        if (customFields != null && !customFields.isEmpty()) {
            final Set<Integer> customFieldTypeIds = customFields.keySet();
            customFieldTypeIds.forEach(customFieldTypeId -> {
                final FieldType fieldType = fieldTypeRepository.getReferenceById(customFieldTypeId);
                final List<WorkFlowCustomFieldLabel> customField = customFields.get(customFieldTypeId);
                customField.forEach(label -> {
                    final String customLabel = label.getLabel();
                    final Label customLabelObj = new Label();
                    customLabelObj.setCompany(workflow.getCompany());
                    customLabelObj.setFieldType(fieldType);
                    customLabelObj.setName(customLabel);
                    labelRepository.save(customLabelObj);
                    final List<Label> latestLabels = labelRepository.findLatestLabelsByCompany(workflow.getCompany());
                    final Label latestLabel = latestLabels.isEmpty() ? null : latestLabels.get(0);

                    label.getItems().forEach(item -> {
                        final Item item1 = new Item();
                        item1.setCompany(workflow.getCompany());
                        item1.setLabel(latestLabel);
                        item1.setValue(item);
                        item1.setWorkflow(workflow);
                        itemRepository.save(item1);
                    });
                });
            });
        }
    }

    /**
     * Create a new workflow.
     */
    @Transactional
    public Workflow createWorkflow(final Long companyId, final WorkflowRequest workflowRequest) {
        // Validate the company
        Validator.validateCompany(companyId);

        if (workflowRequest.getCustomFields() != null && !workflowRequest.getCustomFields().isEmpty()) {
            Validator.validateCustomFieldType(workflowRequest.getCustomFields().keySet());
        }

        // Retrieve associated workflows by their IDs
        List<Workflow> associatedCategories = workflowRequest.getAssociatedWorkflows() == null
                ? List.of()
                : workflowRepository.findAllById(workflowRequest.getAssociatedWorkflows());

        // Retrieve the company
        Company company = companyRepository.findById(companyId)
                .orElseThrow(() -> new IllegalArgumentException(MessageConstants.COMPANY_NOT_FOUND));

        // Create a new workflow entity
        Workflow workflow = new Workflow();
        workflow.setName(workflowRequest.getName());
        workflow.setWorkflowIcon(workflowRequest.getWorkflowIcon());
        workflow.setAutoAssignment(workflowRequest.isAutoAssignment());
        workflow.setCompany(company);
        workflow.setClubbedWithOtherWorkflows(workflowRequest.isClubbedWithOtherWorkflows());
        workflow.setNodeStructure(workflowRequest.getNodeStructure());
        workflow.setNodePositions(workflowRequest.getNodePositions());

        // Set associated workflows
        workflow.setWorkflows(associatedCategories);

        // Map workflow steps
        if (workflowRequest.getStepRequests() != null) {
            List<WorkflowStep> workflowSteps = workflowRequest.getStepRequests().stream().map(stepRequest -> {
                WorkflowStep step = new WorkflowStep();
                step.setStepName(stepRequest.getStepName());
                step.setStepIcon(stepRequest.getStepIcon());
                step.setEta(stepRequest.getEta());
                step.setNotificationAlertTime(stepRequest.getNotificationAlertTime());
                step.setStepPosition(stepRequest.getStepPosition());
                step.setWorkflow(workflow);
                return step;
            }).collect(Collectors.toList());
            workflow.setWorkflowSteps(workflowSteps);
        }

        // Save the new workflow
        Workflow savedWorkflow = workflowRepository.save(workflow);
        insertCustomFields(workflowRequest.getCustomFields(), workflow);

        // Ensure associated workflows are updated for mutual relationships
        if (savedWorkflow.getWorkflows() != null && !savedWorkflow.getWorkflows().isEmpty()) {
            updateMutualAssociations(savedWorkflow, savedWorkflow.getWorkflows());
        }

        return savedWorkflow;
    }

    /**
     * Update an existing workflow.
     */
    @Transactional
    public Workflow updateWorkflow(final Long companyId, final Long id, final WorkflowRequest workflowRequest) {
        // Validate the company
        Validator.validateCompany(companyId);

        // Retrieve the workflow by ID, ensuring it's not marked as deleted
        Workflow workflow = workflowRepository.findByIdAndCompanyIdAndIsDeletedFalse(id, companyId)
                .orElseThrow(() -> new IllegalArgumentException(MessageConstants.WORKFLOW_NOT_FOUND));

        // Retrieve the company
        Company company = companyRepository.findById(companyId)
                .orElseThrow(() -> new IllegalArgumentException(MessageConstants.COMPANY_NOT_FOUND));

        // Update workflow fields
        workflow.setName(workflowRequest.getName());
        workflow.setWorkflowIcon(workflowRequest.getWorkflowIcon());
        workflow.setAutoAssignment(workflowRequest.isAutoAssignment());
        workflow.setCompany(company);
        workflow.setClubbedWithOtherWorkflows(workflowRequest.isClubbedWithOtherWorkflows());
        workflow.setNodeStructure(workflowRequest.getNodeStructure());
        workflow.setNodePositions(workflowRequest.getNodePositions());

        // Update associated workflows
        List<Workflow> associatedCategories = workflowRequest.getAssociatedWorkflows() == null
                ? List.of()
                : workflowRepository.findAllById(workflowRequest.getAssociatedWorkflows());
        workflow.setWorkflows(associatedCategories);

        // Update workflow steps
        if (workflowRequest.getStepRequests() != null) {
            List<WorkflowStep> updatedSteps = workflowRequest.getStepRequests().stream().map(stepRequest -> {
                WorkflowStep step = new WorkflowStep();
                step.setStepName(stepRequest.getStepName());
                step.setStepIcon(stepRequest.getStepIcon());
                step.setEta(stepRequest.getEta());
                step.setNotificationAlertTime(stepRequest.getNotificationAlertTime());
                step.setStepPosition(stepRequest.getStepPosition());
                step.setWorkflow(workflow);
                return step;
            }).collect(Collectors.toList());

            // Update steps in the workflow
            workflow.setWorkflowSteps(updatedSteps);
        }

        // Save the updated workflow
        Workflow updatedWorkflow = workflowRepository.save(workflow);

        // Ensure mutual associations for updated associated workflows
        if (!associatedCategories.isEmpty()) {
            updateMutualAssociations(updatedWorkflow, associatedCategories);
        }

        return updatedWorkflow;
    }

    /**
     * Soft-delete a workflow by setting its `isDeleted` flag to true.
     */
    public Workflow deleteWorkflow(final Long companyId, final Long id) {
        // Validate the company
        Validator.validateCompany(companyId);

        Workflow workflow = workflowRepository.findByIdAndCompanyIdAndIsDeletedFalse(id, companyId)
                .orElseThrow(() -> new IllegalArgumentException(MessageConstants.WORKFLOW_NOT_FOUND));

        workflow.setIsDeleted(true);
        return workflowRepository.save(workflow);
    }

    public List<WorkflowResponse> getWorkflowsByIds(final List<Long> workflowIds) {
        if (workflowIds == null || workflowIds.isEmpty()) {
            return Collections.emptyList();
        }

        List<Workflow> workflows = workflowRepository.findAllById(workflowIds);

        return workflows.stream()
                .map(this::mapToWorkflowResponse)
                .collect(Collectors.toList());
    }
}