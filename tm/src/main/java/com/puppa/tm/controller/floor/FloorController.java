package com.puppa.tm.controller.floor;

import com.puppa.tm.dto.floor.FloorRequest;
import com.puppa.tm.dto.floor.FloorResponse;
import com.puppa.tm.dto.common.ApiResponse;
import com.puppa.tm.entity.floor.Floor;
import com.puppa.tm.security.SecureEndpoint;
import com.puppa.tm.service.floor.FloorService;
import com.puppa.tm.utility.constants.MessageConstants;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/floor")
public class FloorController {

    private final FloorService floorService;

    @Autowired
    public FloorController(FloorService floorService) {
        this.floorService = floorService;
    }

    @SecureEndpoint(roles = {"ADMIN", "SUPERVISOR", "USER"})
    @GetMapping("/{companyId}/floors")
    public ResponseEntity<ApiResponse<List<FloorResponse>>> getAllFloorsByCompany(@PathVariable final Long companyId) {
        try {
            List<Floor> floors = floorService.getAllFloors(companyId);
            List<FloorResponse> floorResponses = floors.stream()
                    .map(floor -> floorService.convertToFloorResponse(floor))
                    .collect(Collectors.toList());
            return ResponseEntity.ok(new ApiResponse<>(true, MessageConstants.FLOOR_FETCH_SUCCESS, floorResponses));
        } catch (Exception e) {
            e.printStackTrace();
            return new ResponseEntity<>(new ApiResponse<>(false, MessageConstants.FLOOR_FETCH_FAILURE, null), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @SecureEndpoint(roles = {"ADMIN", "SUPERVISOR", "USER"})
    @GetMapping("/{companyId}/{id}")
    public ResponseEntity<ApiResponse<FloorResponse>> getFloorById(@PathVariable final Long companyId,
                                                                   @PathVariable final Long id) {
        try {
            return floorService.getFloorById(companyId, id)
                    .map(floor -> ResponseEntity.ok(new ApiResponse<>(true, MessageConstants.FLOOR_FOUND, floorService.convertToFloorResponse(floor))))
                    .orElse(new ResponseEntity<>(new ApiResponse<>(false, MessageConstants.FLOOR_NOT_FOUND, null), HttpStatus.NOT_FOUND));
        } catch (Exception e) {
            e.printStackTrace();
            return new ResponseEntity<>(new ApiResponse<>(false, MessageConstants.ERROR_OCCURRED, null), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @SecureEndpoint(roles = {"ADMIN", "SUPERVISOR"})
    @PostMapping("/{companyId}/create")
    public ResponseEntity<ApiResponse<FloorResponse>> createFloor(@PathVariable final Long companyId,
                                                                  @RequestBody final FloorRequest floorRequest) {
        try {
            Floor createdFloor = floorService.createFloor(companyId, floorRequest);
            FloorResponse floorResponse = floorService.convertToFloorResponse(createdFloor);
            return new ResponseEntity<>(new ApiResponse<>(true, MessageConstants.FLOOR_CREATE_SUCCESS, floorResponse), HttpStatus.CREATED);
        } catch (Exception e) {
            e.printStackTrace();
            return new ResponseEntity<>(new ApiResponse<>(false, MessageConstants.FLOOR_CREATE_FAILURE, null), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @SecureEndpoint(roles = {"ADMIN", "SUPERVISOR"})
    @PutMapping("/{companyId}/{id}/update")
    public ResponseEntity<ApiResponse<FloorResponse>> updateFloor(@PathVariable final Long companyId,
                                                                  @PathVariable final Long id,
                                                                  @RequestBody final FloorRequest floorRequest) {
        try {
            Floor updatedFloor = floorService.updateFloor(companyId, id, floorRequest);
            FloorResponse floorResponse = floorService.convertToFloorResponse(updatedFloor);
            return ResponseEntity.ok(new ApiResponse<>(true, MessageConstants.FLOOR_UPDATE_SUCCESS, floorResponse));
        } catch (IllegalArgumentException e) {
            return new ResponseEntity<>(new ApiResponse<>(false, MessageConstants.FLOOR_NOT_FOUND, null), HttpStatus.NOT_FOUND);
        } catch (Exception e) {
            e.printStackTrace();
            return new ResponseEntity<>(new ApiResponse<>(false, MessageConstants.ERROR_OCCURRED, null), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @SecureEndpoint(roles = {"ADMIN"})
    @DeleteMapping("/{companyId}/{id}/delete")
    public ResponseEntity<ApiResponse<FloorResponse>> deleteFloor(@PathVariable final Long companyId,
                                                                  @PathVariable final Long id) {
        try {
            Floor deletedFloor = floorService.deleteFloor(companyId, id);
            FloorResponse floorResponse = floorService.convertToFloorResponse(deletedFloor);
            return ResponseEntity.ok(new ApiResponse<>(true, MessageConstants.FLOOR_DELETE_SUCCESS, floorResponse));
        } catch (IllegalArgumentException e) {
            return new ResponseEntity<>(new ApiResponse<>(false, MessageConstants.FLOOR_NOT_FOUND, null), HttpStatus.NOT_FOUND);
        } catch (Exception e) {
            e.printStackTrace();
            return new ResponseEntity<>(new ApiResponse<>(false, MessageConstants.ERROR_OCCURRED, null), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
}
