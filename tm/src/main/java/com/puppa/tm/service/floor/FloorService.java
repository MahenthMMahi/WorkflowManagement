package com.puppa.tm.service.floor;

import com.puppa.tm.dto.building.BuildingResponse;
import com.puppa.tm.dto.company.CompanyResponse;
import com.puppa.tm.dto.floor.FloorRequest;
import com.puppa.tm.dto.floor.FloorResponse;
import com.puppa.tm.entity.building.Building;
import com.puppa.tm.entity.company.Company;
import com.puppa.tm.entity.floor.Floor;
import com.puppa.tm.repository.building.BuildingRepository;
import com.puppa.tm.repository.company.CompanyRepository;
import com.puppa.tm.repository.floor.FloorRepository;
import com.puppa.tm.utility.common.Validator;
import com.puppa.tm.utility.constants.MessageConstants;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class FloorService {

    private final FloorRepository floorRepository;
    private final BuildingRepository buildingRepository;
    private final CompanyRepository companyRepository;

    @Autowired
    public FloorService(final FloorRepository floorRepository,
                        final BuildingRepository buildingRepository,
                        final CompanyRepository companyRepository) {
        this.floorRepository = floorRepository;
        this.buildingRepository = buildingRepository;
        this.companyRepository = companyRepository;
    }

    /**
     * Retrieve all non-deleted floors for a specific company.
     */
    public List<Floor> getAllFloors(final Long companyId) {
        // Validate the company
        Validator.validateCompany(companyId);

        // Fetch floors by company
        return floorRepository.findByIsDeletedFalseAndBuildingCompanyId(companyId);
    }

    /**
     * Retrieve a single non-deleted floor by its ID and company ID.
     */
    public Optional<Floor> getFloorById(final Long companyId, final Long id) {
        // Validate the company
        Validator.validateCompany(companyId);

        // Fetch the floor
        return floorRepository.findByIdAndIsDeletedFalseAndBuildingCompanyId(id, companyId);
    }

    /**
     * Generate the next available floor number for a building within a company.
     */
    @Transactional
    public Integer generateNextFloorNumber(final Long companyId, final Long buildingId) {

        Building building = buildingRepository.findByIdAndIsDeletedFalseAndCompanyId(buildingId, companyId)
                .orElseThrow(() -> new IllegalArgumentException(MessageConstants.BUILDING_NOT_FOUND));

        Integer buildingCode = building.getBuildingCode();
        if (buildingCode == null) {
            throw new IllegalArgumentException("Building code cannot be null.");
        }

        int startFloorCode = (buildingCode * 1000) + 100;
        int endFloorCode = startFloorCode + 899;

        Integer maxFloorCode = floorRepository.findMaxFloorCodeInRange(buildingId, startFloorCode, endFloorCode);

        if (maxFloorCode == null) {
            return startFloorCode;
        }
        if (maxFloorCode >= endFloorCode) {
            throw new IllegalStateException("Maximum floor limit reached for building " + buildingCode);
        }

        return maxFloorCode + 1;
    }

    /**
     * Create a new floor and associate it with a building within a company.
     */
    public Floor createFloor(final Long companyId, final FloorRequest floorRequest) {
        // Validate the company and building
        Validator.validateCompany(companyId);
        Validator.validateBuildingExists(floorRequest.getBuildingId(), companyId);

        Building building = buildingRepository.findByIdAndIsDeletedFalseAndCompanyId(floorRequest.getBuildingId(), companyId)
                .orElseThrow(() -> new IllegalArgumentException(MessageConstants.BUILDING_NOT_FOUND));

       // Fetch the company entity
        Company company = companyRepository.findById(companyId)
                .orElseThrow(() -> new IllegalArgumentException("Company not found with ID: " + companyId));
        Integer nextFloorCode = generateNextFloorNumber(companyId, building.getId());

        Floor floor = new Floor();
        floor.setName(floorRequest.getName());
        floor.setFloorCode(nextFloorCode);
        floor.setCompany(company);
        floor.setBuilding(building);

        return floorRepository.save(floor);
    }

    /**
     * Update an existing floor within a company.
     */
    public Floor updateFloor(final Long companyId, final Long id, final FloorRequest floorRequest) {
        // Validate the company
        Validator.validateCompany(companyId);

        // Fetch the floor
        Floor floor = floorRepository.findByIdAndIsDeletedFalseAndBuildingCompanyId(id, companyId)
                .orElseThrow(() -> new IllegalArgumentException(MessageConstants.FLOOR_NOT_FOUND));

        // Validate building existence
        Validator.validateBuildingExists(floorRequest.getBuildingId(), companyId);

        Building building = buildingRepository.findByIdAndIsDeletedFalseAndCompanyId(floorRequest.getBuildingId(), companyId)
                .orElseThrow(() -> new IllegalArgumentException(MessageConstants.BUILDING_NOT_FOUND));

        // Update floor details
        floor.setName(floorRequest.getName());
        floor.setBuilding(building);

        return floorRepository.save(floor);
    }

    /**
     * Soft-delete a floor by setting its `isDeleted` flag to true within a company.
     */
    public Floor deleteFloor(final Long companyId, final Long id) {
        // Validate the company
        Validator.validateCompany(companyId);

        // Fetch the floor
        Floor floor = floorRepository.findByIdAndIsDeletedFalseAndBuildingCompanyId(id, companyId)
                .orElseThrow(() -> new IllegalArgumentException(MessageConstants.FLOOR_NOT_FOUND));

        floor.setIsDeleted(true);
        return floorRepository.save(floor);
    }

    public FloorResponse convertToFloorResponse(Floor floor) {
        BuildingResponse buildingResponse = new BuildingResponse(
                floor.getBuilding().getId(),
                floor.getBuilding().getName(),
                floor.getBuilding().getBuildingCode()
        );

        CompanyResponse companyResponse = new CompanyResponse(
                floor.getCompany().getId(),
                floor.getCompany().getName(),
                floor.getCompany().getAddress(),
                floor.getCompany().getEmail(),
                floor.getCompany().getPhone()
                );

        return new FloorResponse(
                floor.getId(),
                floor.getName(),
                floor.getFloorCode(),
                buildingResponse,
                companyResponse
        );
    }
}
