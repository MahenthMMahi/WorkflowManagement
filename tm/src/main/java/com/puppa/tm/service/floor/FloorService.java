package com.puppa.tm.service.floor;

import com.puppa.tm.dto.floor.FloorRequest;
import com.puppa.tm.entity.building.Building;
import com.puppa.tm.entity.floor.Floor;
import com.puppa.tm.repository.building.BuildingRepository;
import com.puppa.tm.repository.floor.FloorRepository;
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

    @Autowired
    public FloorService(FloorRepository floorRepository, BuildingRepository buildingRepository) {
        this.floorRepository = floorRepository;
        this.buildingRepository = buildingRepository;
    }

    /**
     * Retrieve all non-deleted floors.
     */
    public List<Floor> getAllFloors() {
        return floorRepository.findByIsDeletedFalse();
    }

    /**
     * Retrieve all non-deleted floors for a specific building.
     */
    public List<Floor> getFloorsByBuilding(final Long buildingId) {
        Building building = buildingRepository.findByIdAndIsDeletedFalse(buildingId)
                .orElseThrow(() -> new IllegalArgumentException(MessageConstants.BUILDING_NOT_FOUND));
        return floorRepository.findByBuildingAndIsDeletedFalse(building);
    }

    /**
     * Retrieve a single non-deleted floor by its ID.
     */
    public Optional<Floor> getFloorById(final Long id) {
        return floorRepository.findByIdAndIsDeletedFalse(id);
    }

    /**
     * Generate the next available floor number for a building.
     */
    @Transactional
    public Integer generateNextFloorNumber(final Long buildingId) {
        // Retrieve the building along with its code
        Building building = buildingRepository.findByIdAndIsDeletedFalse(buildingId)
                .orElseThrow(() -> new IllegalArgumentException(MessageConstants.BUILDING_NOT_FOUND));

        Integer buildingCode = building.getBuildingCode();
        if (buildingCode == null) {
            throw new IllegalArgumentException("Building code cannot be null.");
        }

        // Define the range for the floor numbers
        int startFloorCode = (buildingCode * 1000) + 100;  // e.g., 100100 for building code 100
        int endFloorNumber = startFloorCode + 899; // e.g., 100999 for building code 100

        // Find the current maximum floor number for the building within the range
        Integer maxFloorNumber = floorRepository.findMaxFloorCodeInRange(buildingId, startFloorCode, endFloorNumber);

        // Return the next floor number, or start with the minimum if none exists
        if (maxFloorNumber == null) {
            return startFloorCode; // Start from the base of the range if no floors exist
        }

        // Ensure the new floor number does not exceed the upper limit
        if (maxFloorNumber >= endFloorNumber) {
            throw new IllegalStateException("Maximum floor limit reached for building " + buildingCode);
        }

        return maxFloorNumber + 1;
    }


    /**
     * Create a new floor and associate it with a building.
     */
    public Floor createFloor(final FloorRequest floorRequest) {
        Building building = buildingRepository.findByIdAndIsDeletedFalse(floorRequest.getBuildingId())
                .orElseThrow(() -> new IllegalArgumentException(MessageConstants.BUILDING_NOT_FOUND));

        Integer nextFloorCode = generateNextFloorNumber(building.getId());

        Floor floor = new Floor();
        floor.setName(floorRequest.getName());
        floor.setFloorCode(nextFloorCode);
        floor.setBuilding(building);

        return floorRepository.save(floor);
    }

    /**
     * Update an existing floor and its associated building.
     */
    public Floor updateFloor(final Long id, final FloorRequest floorRequest) {
        Floor floor = floorRepository.findByIdAndIsDeletedFalse(id)
                .orElseThrow(() -> new IllegalArgumentException(MessageConstants.FLOOR_NOT_FOUND));

        Building building = buildingRepository.findByIdAndIsDeletedFalse(floorRequest.getBuildingId())
                .orElseThrow(() -> new IllegalArgumentException(MessageConstants.BUILDING_NOT_FOUND));

        floor.setName(floorRequest.getName());
        floor.setBuilding(building);

        return floorRepository.save(floor);
    }

    /**
     * Soft-delete a floor by setting its `isDeleted` flag to true.
     */
    public Floor deleteFloor(final Long id) {
        Floor floor = floorRepository.findByIdAndIsDeletedFalse(id)
                .orElseThrow(() -> new IllegalArgumentException(MessageConstants.FLOOR_NOT_FOUND));

        floor.setIsDeleted(true);
        return floorRepository.save(floor);
    }
}

