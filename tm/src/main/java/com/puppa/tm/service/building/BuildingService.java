package com.puppa.tm.service.building;

import com.puppa.tm.dto.building.BuildingRequest;
import com.puppa.tm.entity.building.Building;
import com.puppa.tm.entity.company.Company;
import com.puppa.tm.repository.building.BuildingRepository;
import com.puppa.tm.repository.company.CompanyRepository;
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
    public BuildingService(final BuildingRepository buildingRepository, final CompanyRepository companyRepository) {
        this.buildingRepository = buildingRepository;
        this.companyRepository = companyRepository;
    }

    /**
     * Retrieve all non-deleted buildings.
     */
    public List<Building> getAllBuildings() {
        return buildingRepository.findByIsDeletedFalse();
    }

    /**
     * Retrieve all non-deleted buildings for a specific company.
     */
    public List<Building> getBuildingsByCompany(final Long companyId) {
        Company company = companyRepository.findByIdAndIsDeletedFalse(companyId)
                .orElseThrow(() -> new IllegalArgumentException(MessageConstants.COMPANY_NOT_FOUND));
        return buildingRepository.findByCompanyAndIsDeletedFalse(company);
    }

    /**
     * Retrieve a single non-deleted building by its ID.
     */
    public Optional<Building> getBuildingById(final Long id) {
        return buildingRepository.findByIdAndIsDeletedFalse(id);
    }

    /**
     * Generate the next available building code for a company.
     * Building codes range from 100 to 999.
     */
    @Transactional
    public Integer generateNextBuildingCode(final Long companyId) {
        // Fetch the maximum building code for the given company, excluding soft-deleted records
        Integer maxBuildingCode = buildingRepository.findMaxBuildingCodeByCompanyId(companyId);

        if (maxBuildingCode == null) {
            return 100; // Start from 100 if no buildings exist
        } else if (maxBuildingCode >= 999) {
            throw new IllegalStateException(MessageConstants.MAXIMUM_BUILDING_CODE_LIMIT_REACHED);
        }

        return maxBuildingCode + 1;
    }

    /**
     * Create a new building and associate it with a company.
     */
    public Building createBuilding(final BuildingRequest buildingRequest) {
        // Fetch the company
        Company company = companyRepository.findByIdAndIsDeletedFalse(buildingRequest.getCompanyId())
                .orElseThrow(() -> new IllegalArgumentException(MessageConstants.COMPANY_NOT_FOUND));

        // Generate the next building code
        Integer nextBuildingCode = generateNextBuildingCode(company.getId());

        // Create a new building
        Building building = new Building();
        building.setName(buildingRequest.getName());
        building.setBuildingCode(nextBuildingCode);
        building.setCompany(company); // Associate the building with the company

        return buildingRepository.save(building);
    }

    /**
     * Update an existing building and its associated company.
     */
    public Building updateBuilding(final Long id, final BuildingRequest buildingRequest) {
        // Fetch the building
        Building building = buildingRepository.findByIdAndIsDeletedFalse(id)
                .orElseThrow(() -> new IllegalArgumentException(MessageConstants.BUILDING_NOT_FOUND));

        // Fetch the new company
        Company company = companyRepository.findByIdAndIsDeletedFalse(buildingRequest.getCompanyId())
                .orElseThrow(() -> new IllegalArgumentException(MessageConstants.COMPANY_NOT_FOUND));

        // Update the building details
        building.setName(buildingRequest.getName());
        building.setCompany(company); // Update the company association

        return buildingRepository.save(building);
    }

    /**
     * Soft-delete a building by setting its `isDeleted` flag to true.
     */
    public Building deleteBuilding(final Long id) {
        Building building = buildingRepository.findByIdAndIsDeletedFalse(id)
                .orElseThrow(() -> new IllegalArgumentException(MessageConstants.BUILDING_NOT_FOUND));

        // Soft-delete the building
        building.setIsDeleted(true);
        return buildingRepository.save(building);
    }
}
