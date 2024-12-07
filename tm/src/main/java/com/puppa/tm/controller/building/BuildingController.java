package com.puppa.tm.controller.building;

import com.puppa.tm.dto.building.BuildingRequest;
import com.puppa.tm.dto.common.ApiResponse;
import com.puppa.tm.entity.building.Building;
import com.puppa.tm.service.building.BuildingService;
import com.puppa.tm.utility.constants.MessageConstants;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/building")
public class BuildingController {
    private final BuildingService buildingService;

    @Autowired
    public BuildingController(BuildingService buildingService) {
        this.buildingService = buildingService;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<Building>>> getAllBuildings() {
        try {
            List<Building> buildings = buildingService.getAllBuildings();
            return ResponseEntity.ok(new ApiResponse<>(
                    true, MessageConstants.BUILDING_FETCH_SUCCESS, buildings
            ));
        } catch (Exception e) {
            e.printStackTrace();
            return new ResponseEntity<>(new ApiResponse<>(
                    false, MessageConstants.BUILDING_FETCH_FAILURE, null
            ), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<Building>> getBuildingById(@PathVariable final Long id) {
        try {
            return buildingService.getBuildingById(id)
                    .map(building -> ResponseEntity.ok(new ApiResponse<>(
                            true, MessageConstants.BUILDING_FOUND, building
                    )))
                    .orElse(new ResponseEntity<>(new ApiResponse<>(
                            false, MessageConstants.BUILDING_NOT_FOUND, null
                    ), HttpStatus.NOT_FOUND));
        } catch (Exception e) {
            e.printStackTrace();
            return new ResponseEntity<>(new ApiResponse<>(
                    false, MessageConstants.ERROR_OCCURRED, null
            ), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @PostMapping
    public ResponseEntity<ApiResponse<Building>> createBuilding(@RequestBody final BuildingRequest buildingRequest) {
        try {
            Building createdBuilding = buildingService.createBuilding(buildingRequest);
            return new ResponseEntity<>(new ApiResponse<>(
                    true, MessageConstants.BUILDING_CREATE_SUCCESS, createdBuilding
            ), HttpStatus.CREATED);
        } catch (Exception e) {
            e.printStackTrace();
            return new ResponseEntity<>(new ApiResponse<>(
                    false, MessageConstants.BUILDING_CREATE_FAILURE, null
            ), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<Building>> updateBuilding(@PathVariable final Long id,
                                                                @RequestBody final BuildingRequest buildingRequest) {
        try {
            Building updatedBuilding = buildingService.updateBuilding(id, buildingRequest);
            return ResponseEntity.ok(new ApiResponse<>(
                    true, MessageConstants.BUILDING_UPDATE_SUCCESS, updatedBuilding
            ));
        } catch (IllegalArgumentException e) {
            return new ResponseEntity<>(new ApiResponse<>(
                    false, MessageConstants.BUILDING_NOT_FOUND, null
            ), HttpStatus.NOT_FOUND);
        } catch (Exception e) {
            e.printStackTrace();
            return new ResponseEntity<>(new ApiResponse<>(
                    false, MessageConstants.ERROR_OCCURRED, null
            ), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Building>> deleteBuilding(@PathVariable final Long id) {
        try {
            Building deletedBuilding = buildingService.deleteBuilding(id);
            return ResponseEntity.ok(new ApiResponse<>(
                    true, MessageConstants.BUILDING_DELETE_SUCCESS, deletedBuilding
            ));
        } catch (IllegalArgumentException e) {
            return new ResponseEntity<>(new ApiResponse<>(
                    false, MessageConstants.BUILDING_NOT_FOUND, null
            ), HttpStatus.NOT_FOUND);
        } catch (Exception e) {
            e.printStackTrace();
            return new ResponseEntity<>(new ApiResponse<>(
                    false, MessageConstants.ERROR_OCCURRED, null
            ), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
}

