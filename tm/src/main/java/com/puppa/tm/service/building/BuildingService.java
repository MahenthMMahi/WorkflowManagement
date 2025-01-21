package com.puppa.tm.service.building;

import com.puppa.tm.dto.building.BuildingRequest;
import com.puppa.tm.dto.building.BuildingResponse;
import com.puppa.tm.dto.company.CompanyResponse;
import com.puppa.tm.entity.building.Building;
import com.puppa.tm.entity.company.Company;
import com.puppa.tm.repository.building.BuildingRepository;
import com.puppa.tm.repository.company.CompanyRepository;
import com.puppa.tm.utility.common.Validator;
import com.puppa.tm.utility.constants.MessageConstants;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class BuildingService {

    private final BuildingRepository buildingRepository;
    private final CompanyRepository companyRepository;

    @Autowired
    public BuildingService(final BuildingRepository buildingRepository,
                           final CompanyRepository companyRepository) {
        this.buildingRepository = buildingRepository;
        this.companyRepository = companyRepository;
    }

    /**
     * Retrieve all non-deleted buildings within a specific company.
     *
     * @param companyId The ID of the company.
     * @return A list of non-deleted buildings.
     */
    public List<BuildingResponse> getAllBuildingsByCompany(final Long companyId) {
        // Validate the company
        Validator.validateCompany(companyId);

        // Retrieve the buildings from the repository
        List<Building> buildings = buildingRepository.findByIsDeletedFalseAndCompanyId(companyId);

        // Map the buildings to BuildingResponse
        return buildings.stream()
                .map(this::convertToBuildingResponse)
                .collect(Collectors.toList());
    }

    /**
     * Retrieve a specific building by its ID and company ID.
     *
     * @param id        The ID of the building.
     * @param companyId The ID of the company.
     * @return The building details if found.
     */
    /**
     * Retrieve a specific building by its ID and company ID and return as BuildingResponse.
     *
     * @param id        The ID of the building.
     * @param companyId The ID of the company.
     * @return The building details as BuildingResponse if found.
     */
    public Optional<BuildingResponse> getBuildingById(final Long id, final Long companyId) {
        // Validate the company
        Validator.validateCompany(companyId);

        // Retrieve the building by ID
        Optional<Building> building = buildingRepository.findByIdAndIsDeletedFalseAndCompanyId(id, companyId);

        return building.map(this::convertToBuildingResponse);
    }

    /**
     * Create a new building associated with a specific company.
     *
     * @param companyId
     * @param buildingRequest The building creation request object.
     * @return The newly created building.
     */
    @Transactional
    public BuildingResponse createBuilding(final Long companyId, final BuildingRequest buildingRequest) {
        // Validate the company
        Validator.validateCompany(companyId);

        // Fetch the company entity
        Company company = companyRepository.findById(companyId)
                .orElseThrow(() -> new IllegalArgumentException("Company not found with ID: " + companyId));

        // Validate building uniqueness
        Validator.validateBuildingUniqueness(buildingRequest.getName(), companyId);

        // Generate the next available building code
        Integer nextBuildingCode = generateNextBuildingCode(companyId);

        // Create and save the new building
        Building building = new Building();
        building.setName(buildingRequest.getName());
        building.setBuildingCode(nextBuildingCode);
        building.setCompany(company);

        building = buildingRepository.save(building);

        // Return the BuildingResponse
        return convertToBuildingResponse(building);
    }

    /**
     * Update an existing building within a company.
     *
     * @param id              The ID of the building.
     * @param companyId       The ID of the company.
     * @param buildingRequest The building update request object.
     * @return The updated building.
     */
    @Transactional
    public BuildingResponse updateBuilding(final Long companyId, final Long id, final BuildingRequest buildingRequest) {
        // Validate the company and building
        Validator.validateCompany(companyId);
        Validator.validateBuildingExists(id, companyId);

        // Fetch the building and update it
        Building building = buildingRepository.findByIdAndIsDeletedFalseAndCompanyId(id, companyId)
                .orElseThrow(() -> new IllegalArgumentException(MessageConstants.BUILDING_NOT_FOUND));

        // Validate the uniqueness of the new name
        Validator.validateBuildingUniqueness(buildingRequest.getName(), companyId);

        // Update the building's name
        building.setName(buildingRequest.getName());

        // Save the updated building
        building = buildingRepository.save(building);

        // Return the updated BuildingResponse
        return convertToBuildingResponse(building);
    }

    /**
     * Soft-delete a building by setting its `isDeleted` flag to true.
     *
     * @param id        The ID of the building.
     * @param companyId The ID of the company.
     * @return The soft-deleted building.
     */
    @Transactional
    public BuildingResponse deleteBuilding(final Long companyId, final Long id) {
        // Validate the company and building
        Validator.validateCompany(companyId);
        Validator.validateBuildingExists(id, companyId);

        // Fetch the building and soft delete it
        Building building = buildingRepository.findByIdAndIsDeletedFalseAndCompanyId(id, companyId)
                .orElseThrow(() -> new IllegalArgumentException(MessageConstants.BUILDING_NOT_FOUND));

        // Set the building as deleted
        building.setIsDeleted(true);

        // Save the soft-deleted building
        building = buildingRepository.save(building);

        // Return the deleted BuildingResponse
        return convertToBuildingResponse(building);
    }

    /**
     * Generate the next available building code for a specific company.
     * Building codes range from 100 to 999.
     *
     * @param companyId The ID of the company.
     * @return The next available building code.
     */
    @Transactional
    public Integer generateNextBuildingCode(final Long companyId) {
        Integer maxBuildingCode = buildingRepository.findMaxBuildingCodeByCompanyId(companyId);

        if (maxBuildingCode == null) {
            return 100; // Start from 100 if no buildings exist
        } else if (maxBuildingCode >= 999) {
            throw new IllegalStateException(MessageConstants.MAXIMUM_BUILDING_CODE_LIMIT_REACHED);
        }

        return maxBuildingCode + 1;
    }

    /**
     * Convert a Building entity to BuildingResponse.
     *
     * @param building The Building entity.
     * @return The BuildingResponse DTO.
     */
    private BuildingResponse convertToBuildingResponse(Building building) {
        // Convert the Company entity to CompanyResponse
        Company company = building.getCompany();
        CompanyResponse companyResponse = new CompanyResponse(
                company.getId(),
                company.getName(),
                company.getAddress(),
                company.getEmail(),
                company.getPhone());

        // Convert and return the BuildingResponse
        return new BuildingResponse(
                building.getId(),
                building.getName(),
                building.getBuildingCode(),
                companyResponse
        );
    }
}
