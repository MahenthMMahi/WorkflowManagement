package com.puppa.tm.controller.floor;

import com.puppa.tm.dto.floor.FloorRequest;
import com.puppa.tm.dto.floor.FloorResponse;
import com.puppa.tm.dto.common.ApiResponse;
import com.puppa.tm.entity.floor.Floor;
import com.puppa.tm.entity.user.User;
import com.puppa.tm.repository.user.UserRepository;
import com.puppa.tm.security.SecureEndpoint;
import com.puppa.tm.service.floor.FloorService;
import com.puppa.tm.utility.common.AuthUtility;
import com.puppa.tm.utility.constants.MessageConstants;
import com.puppa.tm.utility.constants.RoleConstants;
import jakarta.servlet.http.HttpServletRequest;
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
    @Autowired
    private AuthUtility authUtility;
    @Autowired
    private UserRepository userRepository;

    @SecureEndpoint(roles = {RoleConstants.USER, RoleConstants.ADMIN, RoleConstants.SUPERVISOR})
    @GetMapping()
    public ResponseEntity<ApiResponse<List<FloorResponse>>> getAllFloorsByCompany(final HttpServletRequest request) {
        try {
            Long userId = authUtility.extractUserIdFromToken(request);
            User user = userRepository.findById(userId)
                    .orElseThrow(() -> new IllegalArgumentException(MessageConstants.USER_NOT_FOUND));

            List<Floor> floors = floorService.getAllFloors(user.getCompanyId());
            List<FloorResponse> floorResponses = floors.stream()
                    .map(floor -> floorService.convertToFloorResponse(floor))
                    .collect(Collectors.toList());
            return ResponseEntity.ok(new ApiResponse<>(true, MessageConstants.FLOOR_FETCH_SUCCESS, floorResponses));
        } catch (Exception e) {
            e.printStackTrace();
            return new ResponseEntity<>(new ApiResponse<>(false, MessageConstants.FLOOR_FETCH_FAILURE, null), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @SecureEndpoint(roles = {RoleConstants.USER, RoleConstants.ADMIN, RoleConstants.SUPERVISOR})
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<FloorResponse>> getFloorById(final HttpServletRequest request,
                                                                   @PathVariable final Long id) {
        try {
            Long userId = authUtility.extractUserIdFromToken(request);
            User user = userRepository.findById(userId)
                    .orElseThrow(() -> new IllegalArgumentException(MessageConstants.USER_NOT_FOUND));

            return floorService.getFloorById(user.getCompanyId(), id)
                    .map(floor -> ResponseEntity.ok(new ApiResponse<>(true, MessageConstants.FLOOR_FOUND, floorService.convertToFloorResponse(floor))))
                    .orElse(new ResponseEntity<>(new ApiResponse<>(false, MessageConstants.FLOOR_NOT_FOUND, null), HttpStatus.NOT_FOUND));
        } catch (Exception e) {
            e.printStackTrace();
            return new ResponseEntity<>(new ApiResponse<>(false, MessageConstants.ERROR_OCCURRED, null), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @SecureEndpoint(roles = {RoleConstants.ADMIN, RoleConstants.SUPERVISOR})
    @PostMapping()
    public ResponseEntity<ApiResponse<FloorResponse>> createFloor(final HttpServletRequest request,
                                                                  @RequestBody final FloorRequest floorRequest) {
        try {
            Long userId = authUtility.extractUserIdFromToken(request);
            User user = userRepository.findById(userId)
                    .orElseThrow(() -> new IllegalArgumentException(MessageConstants.USER_NOT_FOUND));

            Floor createdFloor = floorService.createFloor(user.getCompanyId(), floorRequest);
            FloorResponse floorResponse = floorService.convertToFloorResponse(createdFloor);
            return new ResponseEntity<>(new ApiResponse<>(true, MessageConstants.FLOOR_CREATE_SUCCESS, floorResponse), HttpStatus.CREATED);
        } catch (Exception e) {
            e.printStackTrace();
            return new ResponseEntity<>(new ApiResponse<>(false, MessageConstants.FLOOR_CREATE_FAILURE, null), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @SecureEndpoint(roles = {RoleConstants.ADMIN, RoleConstants.SUPERVISOR})
    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<FloorResponse>> updateFloor(final HttpServletRequest request,
                                                                  @PathVariable final Long id,
                                                                  @RequestBody final FloorRequest floorRequest) {
        try {
            Long userId = authUtility.extractUserIdFromToken(request);
            User user = userRepository.findById(userId)
                    .orElseThrow(() -> new IllegalArgumentException(MessageConstants.USER_NOT_FOUND));

            Floor updatedFloor = floorService.updateFloor(user.getCompanyId(), id, floorRequest);
            FloorResponse floorResponse = floorService.convertToFloorResponse(updatedFloor);
            return ResponseEntity.ok(new ApiResponse<>(true, MessageConstants.FLOOR_UPDATE_SUCCESS, floorResponse));
        } catch (IllegalArgumentException e) {
            return new ResponseEntity<>(new ApiResponse<>(false, MessageConstants.FLOOR_NOT_FOUND, null), HttpStatus.NOT_FOUND);
        } catch (Exception e) {
            e.printStackTrace();
            return new ResponseEntity<>(new ApiResponse<>(false, MessageConstants.ERROR_OCCURRED, null), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @SecureEndpoint(roles = {RoleConstants.ADMIN})
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<FloorResponse>> deleteFloor(final HttpServletRequest request,
                                                                  @PathVariable final Long id) {
        try {
            Long userId = authUtility.extractUserIdFromToken(request);
            User user = userRepository.findById(userId)
                    .orElseThrow(() -> new IllegalArgumentException(MessageConstants.USER_NOT_FOUND));

            Floor deletedFloor = floorService.deleteFloor(user.getCompanyId(), id);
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
