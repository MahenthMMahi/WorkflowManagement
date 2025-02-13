package com.puppa.tm.controller.building;

import com.puppa.tm.dto.building.BuildingRequest;
import com.puppa.tm.dto.building.BuildingResponse;
import com.puppa.tm.dto.common.ApiResponse;
import com.puppa.tm.entity.user.User;
import com.puppa.tm.repository.user.UserRepository;
import com.puppa.tm.security.SecureEndpoint;
import com.puppa.tm.service.building.BuildingService;
import com.puppa.tm.utility.common.AuthUtility;
import com.puppa.tm.utility.constants.MessageConstants;
import com.puppa.tm.utility.constants.RoleConstants;
import jakarta.servlet.http.HttpServletRequest;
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
    @Autowired
    private AuthUtility authUtility;
    @Autowired
    private UserRepository userRepository;

    @SecureEndpoint(roles = {RoleConstants.USER, RoleConstants.ADMIN, RoleConstants.SUPERVISOR})
    @GetMapping
    public ResponseEntity<ApiResponse<List<BuildingResponse>>> getAllBuildingsByCompany(final HttpServletRequest request) {
        try {
            Long userId = authUtility.extractUserIdFromToken(request);
            User user = userRepository.findById(userId)
                    .orElseThrow(() -> new IllegalArgumentException(MessageConstants.USER_NOT_FOUND));
            List<BuildingResponse> buildings = buildingService.getAllBuildingsByCompany(user.getCompanyId());
            return ResponseEntity.ok(new ApiResponse<>(true, MessageConstants.BUILDING_FETCH_SUCCESS, buildings));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(new ApiResponse<>(false, e.getMessage(), null));
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ApiResponse<>(false, MessageConstants.BUILDING_FETCH_FAILURE, null));
        }
    }


    @SecureEndpoint(roles = {RoleConstants.USER, RoleConstants.ADMIN, RoleConstants.SUPERVISOR})
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<BuildingResponse>> getBuildingById(final HttpServletRequest request,
                                                                         @PathVariable final Long id) {
        try {
            Long userId = authUtility.extractUserIdFromToken(request);
            User user = userRepository.findById(userId)
                    .orElseThrow(() -> new IllegalArgumentException(MessageConstants.USER_NOT_FOUND));
            return buildingService.getBuildingById(id, user.getCompanyId())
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

    @SecureEndpoint(roles = {RoleConstants.ADMIN, RoleConstants.SUPERVISOR})
    @PostMapping()
    public ResponseEntity<ApiResponse<BuildingResponse>> createBuilding(final HttpServletRequest request,
                                                                        @RequestBody final BuildingRequest buildingRequest) {
        try {
            Long userId = authUtility.extractUserIdFromToken(request);
            User user = userRepository.findById(userId)
                    .orElseThrow(() -> new IllegalArgumentException(MessageConstants.USER_NOT_FOUND));

            BuildingResponse createdBuilding = buildingService.createBuilding(user.getCompanyId(), buildingRequest);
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

    @SecureEndpoint(roles = {RoleConstants.ADMIN, RoleConstants.SUPERVISOR})
    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<BuildingResponse>> updateBuilding(final HttpServletRequest request,
                                                                        @PathVariable final Long id,
                                                                        @RequestBody final BuildingRequest buildingRequest) {
        try {
            Long userId = authUtility.extractUserIdFromToken(request);
            User user = userRepository.findById(userId)
                    .orElseThrow(() -> new IllegalArgumentException(MessageConstants.USER_NOT_FOUND));

            BuildingResponse updatedBuilding = buildingService.updateBuilding(user.getCompanyId(), id, buildingRequest);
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

    @SecureEndpoint(roles = {RoleConstants.ADMIN})
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<BuildingResponse>> deleteBuilding(final HttpServletRequest request,
                                                                        @PathVariable final Long id) {
        try {
            Long userId = authUtility.extractUserIdFromToken(request);
            User user = userRepository.findById(userId)
                    .orElseThrow(() -> new IllegalArgumentException(MessageConstants.USER_NOT_FOUND));

            BuildingResponse deletedBuilding = buildingService.deleteBuilding(user.getCompanyId(), id);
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
