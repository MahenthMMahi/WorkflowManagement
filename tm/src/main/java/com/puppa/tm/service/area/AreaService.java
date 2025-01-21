package com.puppa.tm.service.area;

import com.puppa.tm.dto.area.AreaRequest;
import com.puppa.tm.dto.area.AreaResponse;
import com.puppa.tm.dto.building.BuildingResponse;
import com.puppa.tm.dto.company.CompanyResponse;
import com.puppa.tm.dto.floor.FloorResponse;
import com.puppa.tm.entity.area.Area;
import com.puppa.tm.entity.building.Building;
import com.puppa.tm.entity.company.Company;
import com.puppa.tm.entity.floor.Floor;
import com.puppa.tm.repository.area.AreaRepository;
import com.puppa.tm.repository.building.BuildingRepository;
import com.puppa.tm.repository.company.CompanyRepository;
import com.puppa.tm.repository.floor.FloorRepository;
import com.puppa.tm.utility.common.Validator;
import com.puppa.tm.utility.constants.MessageConstants;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class AreaService {

    private final AreaRepository areaRepository;
    private final FloorRepository floorRepository;
    private final BuildingRepository buildingRepository;
    private final CompanyRepository companyRepository;

    @Autowired
    public AreaService(AreaRepository areaRepository, FloorRepository floorRepository,
                       BuildingRepository buildingRepository, CompanyRepository companyRepository) {
        this.areaRepository = areaRepository;
        this.floorRepository = floorRepository;
        this.buildingRepository = buildingRepository;
        this.companyRepository = companyRepository;
    }

    /**
     * Retrieve all non-deleted areas for a specific company.
     */
    public List<AreaResponse> getAllAreas(Long companyId) {
        Validator.validateCompany(companyId);
        return areaRepository.findByIsDeletedFalseAndFloorBuildingCompanyId(companyId)
                .stream()
                .map(this::convertToAreaResponse)
                .collect(Collectors.toList());
    }

    /**
     * Retrieve a single non-deleted area by its ID and company ID.
     */
    public Optional<AreaResponse> getAreaById(final Long companyId, final Long id) {
        Validator.validateCompany(companyId);
        return areaRepository.findByIdAndIsDeletedFalseAndFloorBuildingCompanyId(id, companyId)
                .map(this::convertToAreaResponse);
    }

    /**
     * Generate the next available area code for a floor.
     */
    @Transactional
    public Integer generateNextAreaCode(final Long companyId, final Integer floorCode) {
        Validator.validateCompany(companyId);
        if (floorCode == null) {
            throw new IllegalArgumentException("Floor code cannot be null.");
        }

        int startAreaCode = (floorCode * 1000) + 100;
        int endAreaCode = startAreaCode + 899;
        Integer maxAreaCode = areaRepository.findMaxAreaCodeInRange(floorCode, startAreaCode, endAreaCode);

        if (maxAreaCode == null) {
            return startAreaCode;
        }
        if (maxAreaCode >= endAreaCode) {
            throw new IllegalStateException("Maximum area limit reached for floor " + floorCode);
        }

        return maxAreaCode + 1;
    }

    /**
     * Create a new area and associate it with a floor within a company.
     */
    public AreaResponse createArea(final Long companyId, final AreaRequest areaRequest) {
        Validator.validateCompany(companyId);
        Floor floor = floorRepository.findByIdAndIsDeletedFalseAndBuildingCompanyId(areaRequest.getFloorId(), companyId)
                .orElseThrow(() -> new IllegalArgumentException(MessageConstants.FLOOR_NOT_FOUND));

        Building building = floor.getBuilding();
        if (building == null || Boolean.TRUE.equals(building.getIsDeleted())) {
            throw new IllegalArgumentException(MessageConstants.BUILDING_NOT_FOUND);
        }

        Company company = companyRepository.findById(companyId)
                .orElseThrow(() -> new IllegalArgumentException("Company not found with ID: " + companyId));

        Integer nextAreaCode = generateNextAreaCode(companyId, floor.getFloorCode());
        Area area = new Area();
        area.setName(areaRequest.getName());
        area.setAreaCode(nextAreaCode);
        area.setCompany(company);
        area.setFloor(floor);
        area.setBuilding(building);

        return convertToAreaResponse(areaRepository.save(area));
    }

    /**
     * Update an existing area within a company.
     */
    public AreaResponse updateArea(final Long companyId, final Long id, final AreaRequest areaRequest) {
        Validator.validateCompany(companyId);

        Area area = areaRepository.findByIdAndIsDeletedFalseAndFloorBuildingCompanyId(id, companyId)
                .orElseThrow(() -> new IllegalArgumentException(MessageConstants.AREA_NOT_FOUND));

        Floor floor = floorRepository.findByIdAndIsDeletedFalseAndBuildingCompanyId(areaRequest.getFloorId(), companyId)
                .orElseThrow(() -> new IllegalArgumentException(MessageConstants.FLOOR_NOT_FOUND));

        area.setName(areaRequest.getName());
        area.setFloor(floor);

        return convertToAreaResponse(areaRepository.save(area));
    }

    /**
     * Soft-delete an area by setting its `isDeleted` flag to true within a company.
     */
    public AreaResponse deleteArea(final Long companyId, final Long id) {
        Validator.validateCompany(companyId);

        Area area = areaRepository.findByIdAndIsDeletedFalseAndFloorBuildingCompanyId(id, companyId)
                .orElseThrow(() -> new IllegalArgumentException(MessageConstants.AREA_NOT_FOUND));

        area.setIsDeleted(true);
        return convertToAreaResponse(areaRepository.save(area));
    }

    /**
     * Convert Area entity to AreaResponse DTO.
     */
    public AreaResponse convertToAreaResponse(final Area area) {
        return new AreaResponse(
                area.getId(),
                area.getName(),
                area.getAreaCode(),
                new CompanyResponse(
                        area.getCompany().getId(),
                        area.getCompany().getName(),
                        area.getCompany().getAddress(),
                        area.getCompany().getEmail(),
                        area.getCompany().getPhone()
                ),
                new BuildingResponse(
                        area.getBuilding().getId(),
                        area.getBuilding().getName(),
                        area.getBuilding().getBuildingCode())
                ,
                new FloorResponse(
                        area.getFloor().getId(),
                        area.getFloor().getName(),
                        area.getFloor().getFloorCode()
                )
        );
    }
}
