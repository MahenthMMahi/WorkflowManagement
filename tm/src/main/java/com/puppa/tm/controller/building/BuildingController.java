package com.puppa.tm.controller.building;

import com.puppa.tm.dto.building.BuildingRequest;
import com.puppa.tm.dto.building.BuildingResponse;
import com.puppa.tm.dto.common.ApiResponse;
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
    public ResponseEntity<ApiResponse<List<BuildingResponse>>> getAllBuildingsByCompany(@PathVariable final Long companyId) {
        try {
            List<BuildingResponse> buildings = buildingService.getAllBuildingsByCompany(companyId);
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
    public ResponseEntity<ApiResponse<BuildingResponse>> getBuildingById(@PathVariable final Long companyId,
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

    @SecureEndpoint(roles = {"ADMIN", "SUPERVISOR"})
    @PostMapping("/{companyId}/create")
    public ResponseEntity<ApiResponse<BuildingResponse>> createBuilding(@PathVariable final Long companyId,
                                                                        @RequestBody final BuildingRequest buildingRequest) {
        try {
            BuildingResponse createdBuilding = buildingService.createBuilding(companyId, buildingRequest);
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
    public ResponseEntity<ApiResponse<BuildingResponse>> updateBuilding(@PathVariable final Long companyId,
                                                                        @PathVariable final Long id,
                                                                        @RequestBody final BuildingRequest buildingRequest) {
        try {
            BuildingResponse updatedBuilding = buildingService.updateBuilding(companyId, id, buildingRequest);
            return ResponseEntity.ok(new ApiResponse<>(
                    true, MessageConstants.BUILDING_UPDATE_SUCCESS, updatedBuilding
            ));
        } catch (Exception e) {
            e.printStackTrace();
            return new ResponseEntity<>(new ApiResponse<>(
                    false, MessageConstants.ERROR_OCCURRED, null
            ), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @SecureEndpoint(roles = {"ADMIN"})
    @DeleteMapping("/{companyId}/{id}/delete")
    public ResponseEntity<ApiResponse<BuildingResponse>> deleteBuilding(@PathVariable final Long companyId,
                                                                        @PathVariable final Long id) {
        try {
            BuildingResponse deletedBuilding = buildingService.deleteBuilding(companyId, id);
            return ResponseEntity.ok(new ApiResponse<>(
                    true, MessageConstants.BUILDING_DELETE_SUCCESS, deletedBuilding
            ));
        } catch (Exception e) {
            e.printStackTrace();
            return new ResponseEntity<>(new ApiResponse<>(
                    false, MessageConstants.ERROR_OCCURRED, null
            ), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
}
