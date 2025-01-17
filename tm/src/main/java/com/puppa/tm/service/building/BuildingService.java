package com.puppa.tm.service.building;

import com.puppa.tm.dto.building.BuildingRequest;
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
    public List<Building> getAllBuildingsByCompany(final Long companyId) {
        // Validate the company
        Validator.validateCompany(companyId);

        return buildingRepository.findByIsDeletedFalseAndCompanyId(companyId);
    }

    /**
     * Retrieve a specific building by its ID and company ID.
     *
     * @param id        The ID of the building.
     * @param companyId The ID of the company.
     * @return The building details if found.
     */
    public Optional<Building> getBuildingById(final Long id, final Long companyId) {
        Validator.validateCompany(companyId);
        Validator.validateBuildingExists(id, companyId);

        return buildingRepository.findByIdAndIsDeletedFalseAndCompanyId(id, companyId);
    }

    /**
     * Create a new building associated with a specific company.
     *
     * @param companyId
     * @param buildingRequest The building creation request object.
     * @return The newly created building.
     */
    @Transactional
    public Building createBuilding(final Long companyId, final BuildingRequest buildingRequest) {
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
        building.setCompany(company); // Set the Company object

        return buildingRepository.save(building);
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
    public Building updateBuilding(final Long id, Long companyId, final BuildingRequest buildingRequest) {
        // Validate the company
        Validator.validateCompany(companyId);

        // Validate building existence
        Validator.validateBuildingExists(id, companyId);

        // Validate building name uniqueness
        Validator.validateBuildingUniqueness(buildingRequest.getName(), companyId);

        // Fetch the building
        Building building = buildingRepository.findByIdAndIsDeletedFalseAndCompanyId(id, companyId)
                .orElseThrow(() -> new IllegalArgumentException(MessageConstants.BUILDING_NOT_FOUND));

        // Update building details
        building.setName(buildingRequest.getName());

        return buildingRepository.save(building);
    }

    /**
     * Soft-delete a building by setting its `isDeleted` flag to true.
     *
     * @param id        The ID of the building.
     * @param companyId The ID of the company.
     * @return The soft-deleted building.
     */
    @Transactional
    public Building deleteBuilding(final Long id, final Long companyId) {
        // Validate the company
        Validator.validateCompany(companyId);

        // Validate building existence
        Validator.validateBuildingExists(id, companyId);

        // Fetch and soft-delete the building
        Building building = buildingRepository.findByIdAndIsDeletedFalseAndCompanyId(id, companyId)
                .orElseThrow(() -> new IllegalArgumentException(MessageConstants.BUILDING_NOT_FOUND));

        building.setIsDeleted(true);

        return buildingRepository.save(building);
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
}
