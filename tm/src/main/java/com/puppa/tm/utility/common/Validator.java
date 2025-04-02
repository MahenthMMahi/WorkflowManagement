package com.puppa.tm.utility.common;

import com.puppa.tm.dto.user.UserCreateUpdateRequest;
import com.puppa.tm.repository.building.BuildingRepository;
import com.puppa.tm.repository.company.CompanyRepository;
import com.puppa.tm.repository.customField.FieldTypeRepository;
import com.puppa.tm.repository.user.UserRepository;
import com.puppa.tm.repository.workflow.WorkflowRepository;
import com.puppa.tm.utility.constants.MessageConstants;
import com.puppa.tm.utility.exception.ValidationException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.Set;

@Component
public class Validator {

    private static CompanyRepository companyRepository;
    private static UserRepository userRepository;
    private static BuildingRepository buildingRepository;
    private static WorkflowRepository workflowRepository;
    private static FieldTypeRepository fieldTypeRepository;

    @Autowired
    public Validator(final CompanyRepository companyRepository, final UserRepository userRepository,
                     final BuildingRepository buildingRepository, final WorkflowRepository workflowRepository,
                     final FieldTypeRepository fieldTypeRepository) {
        Validator.companyRepository = companyRepository;
        Validator.userRepository = userRepository;
        Validator.buildingRepository = buildingRepository;
        Validator.workflowRepository = workflowRepository;
        Validator.fieldTypeRepository = fieldTypeRepository;
    }

    /**
     * Validates if a company exists and is active.
     *
     * @param companyId The company ID to validate.
     * @throws ValidationException If the company ID is invalid or inactive.
     */
    public static void validateCompany(final Long companyId) {
        boolean companyExists = companyRepository.existsById(companyId);
        if (!companyExists) {
            throw new ValidationException("Invalid company ID: " + companyId);
        }
    }

    /**
     * Validates if a user already exists in the specified company by username or email.
     *
     * @param username The username to check.
     * @param email    The email to check.
     * @param companyId The company ID associated with the user.
     * @throws ValidationException If the user already exists.
     */
    public static void validateUserUniqueness(String username, String email, Long companyId) {
        if (userRepository.existsByUsernameAndCompanyId(username, companyId)) {
            throw new IllegalArgumentException("Username already exists in this company.");
        }
        if (userRepository.existsByEmailAndCompanyId(email, companyId)) {
            throw new IllegalArgumentException("Email already exists in this company.");
        }
    }


    /**
     * Validates if a user exists and is not marked as deleted.
     *
     * @param userId    The user ID to validate.
     * @param companyId
     * @throws ValidationException If the user does not exist or is marked as deleted.
     */
    public static void validateUserExistence(final Long userId, final Long companyId) {
        boolean userExists = userRepository.findByIdAndIsDeletedFalseAndCompanyId(userId, companyId).isPresent();
        if (!userExists) {
            throw new ValidationException(MessageConstants.USER_NOT_FOUND);
        }
    }

    /**
     * Validates the required fields in a UserCreateUpdateRequest.
     *
     * @param request    The user creation or update request to validate.
     * @param passwordUpdateFlag
     * @throws ValidationException If any required field is invalid.
     */
    public static void validateUserRequest(final UserCreateUpdateRequest request, final boolean passwordUpdateFlag) {
        if (!StringUtils.hasText(request.getUsername())) {
            throw new ValidationException("Username is required.");
        }
        if (!StringUtils.hasText(request.getEmail())) {
            throw new ValidationException("Email is required.");
        }

        if (passwordUpdateFlag){
            if (!StringUtils.hasText(request.getPassword())) {
                throw new ValidationException("Password is required.");
            }
            if (request.getPassword().length() < 5) {
                throw new ValidationException("Password must be at least 5 characters long.");
            }
        }
    }

    /**
     * Validates if a building exists in a specific company and is not marked as deleted.
     *
     * @param buildingId The building ID to validate.
     * @param companyId  The company ID associated with the building.
     * @throws ValidationException If the building does not exist or is marked as deleted.
     */
    public static void validateBuildingExists(final Long buildingId, final Long companyId) {
        boolean buildingExists = buildingRepository.findByIdAndIsDeletedFalseAndCompanyId(buildingId, companyId).isPresent();
        if (!buildingExists) {
            throw new ValidationException(MessageConstants.BUILDING_NOT_FOUND);
        }
    }

    /**
     * Validates if a building with the same name already exists in the specified company.
     *
     * @param name      The building name to check.
     * @param companyId The company ID associated with the building.
     * @throws ValidationException If a building with the same name already exists.
     */
    public static void validateBuildingUniqueness(final String name, final Long companyId) {
        boolean buildingExists = buildingRepository.existsByNameAndIsDeletedFalseAndCompanyId(name, companyId);
        if (buildingExists) {
            throw new ValidationException(MessageConstants.BUILDING_NAME_ALREADY_EXISTS);
        }
    }

    /**
     * Validates if all workflows exist and are active within the specified company.
     *
     * @param workflowIds The list of workflow IDs to validate.
     * @param companyId   The company ID associated with the workflows.
     * @throws ValidationException If any workflow does not exist or is inactive.
     */
    public static void validateWorkflows(final List<Long> workflowIds, final Long companyId) {
        if (workflowIds == null || workflowIds.isEmpty()) {
            throw new ValidationException("Workflows list cannot be empty.");
        }
        for (Long workflowId : workflowIds) {
            boolean workflowExists = workflowRepository.existsByIdAndCompanyId(workflowId, companyId);
            if (!workflowExists) {
                throw new ValidationException("Invalid workflow ID: " + workflowId);
            }
        }
    }

    public static void validateCustomFieldType(final Set<Integer> typeIds) {;
        for (Integer typeId : typeIds) {
            boolean workFlowFieldTypeExist = fieldTypeRepository.existsById(typeId);
            if (!workFlowFieldTypeExist)
                throw new ValidationException("Invalid custom field typeId: " + typeId);
        }
    }
}
