package com.puppa.tm.service.assignee;

import com.puppa.tm.dto.area.AreaResponse;
import com.puppa.tm.dto.assignee.AssigneeRequest;
import com.puppa.tm.dto.assignee.AssigneeResponse;
import com.puppa.tm.dto.company.CompanyResponse;
import com.puppa.tm.entity.area.Area;
import com.puppa.tm.entity.assignee.Assignee;
import com.puppa.tm.entity.company.Company;
import com.puppa.tm.entity.user.User;
import com.puppa.tm.repository.assignee.AssigneeRepository;
import com.puppa.tm.repository.area.AreaRepository;
import com.puppa.tm.repository.company.CompanyRepository;
import com.puppa.tm.utility.constants.MessageConstants;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.puppa.tm.utility.assignee.AssigneeStatus;


import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class AssigneeService {

    private final AssigneeRepository assigneeRepository;
    private final AreaRepository areaRepository;
    private final CompanyRepository companyRepository;

    @Autowired
    public AssigneeService(final AssigneeRepository assigneeRepository, final AreaRepository areaRepository,
                           final CompanyRepository companyRepository) {
        this.assigneeRepository = assigneeRepository;
        this.areaRepository = areaRepository;
        this.companyRepository = companyRepository;
    }

    /**
     * Retrieve all non-deleted assignees for a specific company.
     */
    public List<AssigneeResponse> getAllAssignees(final Long companyId) {
        validateCompany(companyId);
        List<Assignee> assignees = assigneeRepository.findByIsDeletedFalseAndCompanyId(companyId);
        return assignees.stream().map(this::convertToAssigneeResponse).collect(Collectors.toList());
    }

    /**
     * Retrieve a specific non-deleted assignee by ID and company ID.
     */
    public Optional<AssigneeResponse> getAssigneeById(final Long companyId, final Long id) {
        validateCompany(companyId);
        Optional<Assignee> assigneeOpt = assigneeRepository.findByIdAndIsDeletedFalseAndCompanyId(id, companyId);
        return assigneeOpt.map(this::convertToAssigneeResponse);
    }

    /**
     * Create a new assignee and associate it with a home location and company.
     */
    public AssigneeResponse createAssignee(final User user, final AssigneeRequest assigneeRequest) {
        Company company = validateCompany(user.getCompanyId());

        Area homeLocation = areaRepository.findByIdAndIsDeletedFalseAndFloorBuildingCompanyId(
                        assigneeRequest.getHomeLocation(), user.getCompanyId())
                .orElseThrow(() -> new IllegalArgumentException(MessageConstants.AREA_NOT_FOUND));

        Assignee assignee = new Assignee();
        assignee.setName(assigneeRequest.getName());
        assignee.setPhone(assigneeRequest.getPhone());
        assignee.setGender(assigneeRequest.getGender());
        assignee.setHomeLocation(homeLocation);
        assignee.setCompany(company);
        assignee.setStatus(AssigneeStatus.OFF_DUTY);
        assignee.setWorkLoadIndex(0);
        assignee.setCreatedBy(user);
        assignee.setUpdatedBy(user);
        assignee.setCreatedAt(LocalDateTime.now());
        assignee.setUpdatedAt(LocalDateTime.now());

        Assignee savedAssignee = assigneeRepository.save(assignee);
        return convertToAssigneeResponse(savedAssignee);
    }

    /**
     * Update an existing assignee's details and home location within a company.
     */
    public AssigneeResponse updateAssignee(final User user, final Long id, final AssigneeRequest assigneeRequest) {
        validateCompany(user.getCompanyId());

        Assignee assignee = assigneeRepository.findByIdAndIsDeletedFalseAndCompanyId(id, user.getCompanyId())
                .orElseThrow(() -> new IllegalArgumentException(MessageConstants.ASSIGNEE_NOT_FOUND));

        Area homeLocation = areaRepository.findByIdAndIsDeletedFalseAndFloorBuildingCompanyId(
                        assigneeRequest.getHomeLocation(), user.getCompanyId())
                .orElseThrow(() -> new IllegalArgumentException(MessageConstants.AREA_NOT_FOUND));

        assignee.setName(assigneeRequest.getName());
        assignee.setPhone(assigneeRequest.getPhone());
        assignee.setGender(assigneeRequest.getGender());
        assignee.setHomeLocation(homeLocation);
        assignee.setUpdatedAt(LocalDateTime.now());
        assignee.setUpdatedBy(user);

        Assignee updatedAssignee = assigneeRepository.save(assignee);
        return convertToAssigneeResponse(updatedAssignee);
    }

    /**
     * Soft-delete an assignee by setting its `isDeleted` flag to true within a company.
     */
    public AssigneeResponse deleteAssignee(final Long companyId, final Long id) {
        validateCompany(companyId);

        Assignee assignee = assigneeRepository.findByIdAndIsDeletedFalseAndCompanyId(id, companyId)
                .orElseThrow(() -> new IllegalArgumentException(MessageConstants.ASSIGNEE_NOT_FOUND));

        assignee.setIsDeleted(true);
        Assignee deletedAssignee = assigneeRepository.save(assignee);
        return convertToAssigneeResponse(deletedAssignee);
    }

    /**
     * Validate the existence of a company.
     */
    private Company validateCompany(final Long companyId) {
        return companyRepository.findById(companyId)
                .orElseThrow(() -> new IllegalArgumentException("Company not found with ID: " + companyId));
    }

    /**
     * Convert an Assignee entity to AssigneeResponse DTO.
     */
    public AssigneeResponse convertToAssigneeResponse(Assignee assignee) {
        AssigneeResponse response = new AssigneeResponse();

        // Setting basic fields for Assignee
        response.setId(assignee.getId());
        response.setName(assignee.getName());
        response.setPhone(assignee.getPhone());
        response.setGender(assignee.getGender());
        response.setStatus(assignee.getStatus());
        response.setWorkLoadIndex(assignee.getWorkLoadIndex());
        response.setCreatedBy(assignee.getCreatedBy() != null ? assignee.getCreatedBy().getUsername() : null);
        response.setUpdatedBy(assignee.getUpdatedBy() != null ? assignee.getUpdatedBy().getUsername() : null);
        response.setCreatedAt(assignee.getCreatedAt());
        response.setUpdatedAt(assignee.getUpdatedAt());

        // Mapping AreaResponse assuming Assignee has a reference to Area entity
        if (assignee.getHomeLocation() != null) {
            AreaResponse areaResponse = new AreaResponse();
            areaResponse.setId(assignee.getHomeLocation().getId());
            areaResponse.setName(assignee.getHomeLocation().getName());
            areaResponse.setAreaCode(assignee.getHomeLocation().getAreaCode());

            response.setHomeLocation(areaResponse);
        }

        // Mapping CompanyResponse assuming Assignee has a reference to Company entity
        if (assignee.getCompany() != null) {
            CompanyResponse companyResponse = new CompanyResponse(
                    assignee.getCompany().getId(),
                    assignee.getCompany().getName(),
                    assignee.getCompany().getAddress(),
                    assignee.getCompany().getEmail(),
                    assignee.getCompany().getPhone()
            );
            response.setCompany(companyResponse);
        }
        return response;
    }
}
