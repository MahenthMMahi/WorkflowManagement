package com.puppa.tm.controller.floor;

import com.puppa.tm.dto.floor.FloorRequest;
import com.puppa.tm.dto.common.ApiResponse;
import com.puppa.tm.entity.floor.Floor;
import com.puppa.tm.service.floor.FloorService;
import com.puppa.tm.utility.constants.MessageConstants;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/floor")
public class FloorController {
    private final FloorService floorService;

    @Autowired
    public FloorController(FloorService floorService) {
        this.floorService = floorService;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<Floor>>> getAllFloors() {
        try {
            List<Floor> floors = floorService.getAllFloors();
            return ResponseEntity.ok(new ApiResponse<>(
                    true, MessageConstants.FLOOR_FETCH_SUCCESS, floors
            ));
        } catch (Exception e) {
            e.printStackTrace();
            return new ResponseEntity<>(new ApiResponse<>(
                    false, MessageConstants.FLOOR_FETCH_FAILURE, null
            ), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<Floor>> getFloorById(@PathVariable final Long id) {
        try {
            return floorService.getFloorById(id)
                    .map(floor -> ResponseEntity.ok(new ApiResponse<>(
                            true, MessageConstants.FLOOR_FOUND, floor
                    )))
                    .orElse(new ResponseEntity<>(new ApiResponse<>(
                            false, MessageConstants.FLOOR_NOT_FOUND, null
                    ), HttpStatus.NOT_FOUND));
        } catch (Exception e) {
            e.printStackTrace();
            return new ResponseEntity<>(new ApiResponse<>(
                    false, MessageConstants.ERROR_OCCURRED, null
            ), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @PostMapping
    public ResponseEntity<ApiResponse<Floor>> createFloor(@RequestBody final FloorRequest floorRequest) {
        try {
            Floor createdFloor = floorService.createFloor(floorRequest);
            return new ResponseEntity<>(new ApiResponse<>(
                    true, MessageConstants.FLOOR_CREATE_SUCCESS, createdFloor
            ), HttpStatus.CREATED);
        } catch (Exception e) {
            e.printStackTrace();
            return new ResponseEntity<>(new ApiResponse<>(
                    false, MessageConstants.FLOOR_CREATE_FAILURE, null
            ), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<Floor>> updateFloor(@PathVariable final Long id,
                                                          @RequestBody final FloorRequest floorRequest) {
        try {
            Floor updatedFloor = floorService.updateFloor(id, floorRequest);
            return ResponseEntity.ok(new ApiResponse<>(
                    true, MessageConstants.FLOOR_UPDATE_SUCCESS, updatedFloor
            ));
        } catch (IllegalArgumentException e) {
            return new ResponseEntity<>(new ApiResponse<>(
                    false, MessageConstants.FLOOR_NOT_FOUND, null
            ), HttpStatus.NOT_FOUND);
        } catch (Exception e) {
            e.printStackTrace();
            return new ResponseEntity<>(new ApiResponse<>(
                    false, MessageConstants.ERROR_OCCURRED, null
            ), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Floor>> deleteFloor(@PathVariable final Long id) {
        try {
            Floor deletedFloor = floorService.deleteFloor(id);
            return ResponseEntity.ok(new ApiResponse<>(
                    true, MessageConstants.FLOOR_DELETE_SUCCESS, deletedFloor
            ));
        } catch (IllegalArgumentException e) {
            return new ResponseEntity<>(new ApiResponse<>(
                    false, MessageConstants.FLOOR_NOT_FOUND, null
            ), HttpStatus.NOT_FOUND);
        } catch (Exception e) {
            e.printStackTrace();
            return new ResponseEntity<>(new ApiResponse<>(
                    false, MessageConstants.ERROR_OCCURRED, null
            ), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
}
