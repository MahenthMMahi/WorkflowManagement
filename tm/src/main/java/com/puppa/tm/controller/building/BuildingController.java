package com.puppa.tm.controller.building;

import com.puppa.tm.dto.building.BuildingRequest;
import com.puppa.tm.dto.common.ApiResponse;
import com.puppa.tm.entity.building.Building;
import com.puppa.tm.security.SecureEndpoint;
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

    @SecureEndpoint(roles = {"ADMIN", "SUPERVISOR"})
    @GetMapping("/{companyId}/buildings")
    public ResponseEntity<ApiResponse<List<Building>>> getAllBuildingsByCompany(@PathVariable final Long companyId) {
        try {
            List<Building> buildings = buildingService.getAllBuildingsByCompany(companyId);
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

    @SecureEndpoint(roles = {"ADMIN", "SUPERVISOR"})
    @GetMapping("/{companyId}/{id}")
    public ResponseEntity<ApiResponse<Building>> getBuildingById(@PathVariable final Long companyId,
                                                                 @PathVariable final Long id) {
        try {
            return buildingService.getBuildingById(id, companyId)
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

    @SecureEndpoint(roles = {"ADMIN"})
    @PostMapping("/{companyId}/create")
    public ResponseEntity<ApiResponse<Building>> createBuilding(@PathVariable final Long companyId,
                                                                @RequestBody final BuildingRequest buildingRequest) {
        try {
            Building createdBuilding = buildingService.createBuilding(companyId, buildingRequest);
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

    @SecureEndpoint(roles = {"ADMIN"})
    @PutMapping("/{companyId}/{id}/update")
    public ResponseEntity<ApiResponse<Building>> updateBuilding(@PathVariable final Long companyId,
                                                                @PathVariable final Long id,
                                                                @RequestBody final BuildingRequest buildingRequest) {
        try {
            Building updatedBuilding = buildingService.updateBuilding(companyId, id, buildingRequest);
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

    @SecureEndpoint(roles = {"ADMIN"})
    @DeleteMapping("/{companyId}/{id}/delete")
    public ResponseEntity<ApiResponse<Building>> deleteBuilding(@PathVariable final Long companyId,
                                                                @PathVariable final Long id) {
        try {
            Building deletedBuilding = buildingService.deleteBuilding(companyId, id);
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
