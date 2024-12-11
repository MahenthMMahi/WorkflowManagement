package com.puppa.tm.service.area;

import com.puppa.tm.dto.area.AreaRequest;
import com.puppa.tm.entity.area.Area;
import com.puppa.tm.entity.building.Building;
import com.puppa.tm.entity.floor.Floor;
import com.puppa.tm.repository.area.AreaRepository;
import com.puppa.tm.repository.floor.FloorRepository;
import com.puppa.tm.utility.constants.MessageConstants;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class AreaService {

    private final AreaRepository areaRepository;
    private final FloorRepository floorRepository;

    @Autowired
    public AreaService(final AreaRepository areaRepository, final FloorRepository floorRepository) {
        this.areaRepository = areaRepository;
        this.floorRepository = floorRepository;
    }

    /**
     * Retrieve all non-deleted areas.
     */
    public List<Area> getAllAreas() {
        return areaRepository.findByIsDeletedFalse();
    }

    /**
     * Retrieve all non-deleted areas for a specific floor.
     */
    public List<Area> getAreasByFloor(final Long floorId) {
        Floor floor = floorRepository.findByIdAndIsDeletedFalse(floorId)
                .orElseThrow(() -> new IllegalArgumentException(MessageConstants.FLOOR_NOT_FOUND));
        return areaRepository.findByFloorAndIsDeletedFalse(floor);
    }

    /**
     * Retrieve a single non-deleted area by its ID.
     */
    public Optional<Area> getAreaById(final Long id) {
        return areaRepository.findByIdAndIsDeletedFalse(id);
    }


    @Transactional
    public Integer generateNextAreaCode(final Integer floorCode) {
        // Ensure floorCode is not null
        if (floorCode == null) {
            throw new IllegalArgumentException("Floor code cannot be null.");
        }

        // Define the range for the area codes
        int startAreaCode = (floorCode * 1000) + 100; // e.g., 100100100 for floorCode 100100
        int endAreaCode = startAreaCode + 899;     // e.g., 100100999 for floorCode 100100

        // Find the current maximum area code for the floor within the range
        Integer maxAreaCode = areaRepository.findMaxAreaCodeInRange(floorCode, startAreaCode, endAreaCode);

        // Return the next area code, or start with the minimum if none exists
        if (maxAreaCode == null) {
            return startAreaCode; // Start from the base of the range if no areas exist
        }

        // Ensure the new area code does not exceed the upper limit
        if (maxAreaCode >= endAreaCode) {
            throw new IllegalStateException("Maximum area limit reached for floor " + floorCode);
        }

        return maxAreaCode + 1;
    }
    /**
     * Create a new area and associate it with a floor.
     */
    public Area createArea(final AreaRequest areaRequest) {
        // Retrieve the floor and ensure it's not soft-deleted
        Floor floor = floorRepository.findByIdAndIsDeletedFalse(areaRequest.getFloorId())
                .orElseThrow(() -> new IllegalArgumentException(MessageConstants.FLOOR_NOT_FOUND));

        // Retrieve the building from the floor
        Building building = floor.getBuilding();
        if (building == null || Boolean.TRUE.equals(building.getIsDeleted())) {
            throw new IllegalArgumentException(MessageConstants.BUILDING_NOT_FOUND);
        }

        // Generate the next area code
        Integer nextAreaCode = generateNextAreaCode(floor.getFloorCode());

        // Create a new area entity
        Area area = new Area();
        area.setName(areaRequest.getName());
        area.setAreaCode(nextAreaCode);
        area.setFloor(floor);
        area.setBuilding(building);


        return areaRepository.save(area);
    }

    /**
     * Update an existing area and its associated floor.
     */
    public Area updateArea(final Long id, final AreaRequest areaRequest) {
        Area area = areaRepository.findByIdAndIsDeletedFalse(id)
                .orElseThrow(() -> new IllegalArgumentException(MessageConstants.AREA_NOT_FOUND));

        Floor floor = floorRepository.findByIdAndIsDeletedFalse(areaRequest.getFloorId())
                .orElseThrow(() -> new IllegalArgumentException(MessageConstants.FLOOR_NOT_FOUND));

        area.setName(areaRequest.getName());
        area.setFloor(floor);

        return areaRepository.save(area);
    }

    /**
     * Soft-delete an area by setting its `isDeleted` flag to true.
     */
    public Area deleteArea(final Long id) {
        Area area = areaRepository.findByIdAndIsDeletedFalse(id)
                .orElseThrow(() -> new IllegalArgumentException(MessageConstants.AREA_NOT_FOUND));

        area.setIsDeleted(true);
        return areaRepository.save(area);
    }
}

