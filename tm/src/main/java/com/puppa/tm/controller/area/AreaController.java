package com.puppa.tm.controller.area;

import com.puppa.tm.dto.area.AreaRequest;
import com.puppa.tm.dto.area.AreaResponse;
import com.puppa.tm.dto.common.ApiResponse;
import com.puppa.tm.service.area.AreaService;
import com.puppa.tm.utility.constants.MessageConstants;
import com.puppa.tm.security.SecureEndpoint;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/area")
public class AreaController {

    private final AreaService areaService;

    @Autowired
    public AreaController(AreaService areaService) {
        this.areaService = areaService;
    }

    @SecureEndpoint(roles = {"ADMIN", "SUPERVISOR", "USER"})
    @GetMapping("/{companyId}/areas")
    public ResponseEntity<ApiResponse<List<AreaResponse>>> getAllAreasByCompany(@PathVariable final Long companyId) {
        try {
            List<AreaResponse> areaResponses = areaService.getAllAreas(companyId);
            return ResponseEntity.ok(new ApiResponse<>(true, MessageConstants.AREA_FETCH_SUCCESS, areaResponses));
        } catch (Exception e) {
            e.printStackTrace();
            return new ResponseEntity<>(new ApiResponse<>(false, MessageConstants.AREA_FETCH_FAILURE, null), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @SecureEndpoint(roles = {"ADMIN", "SUPERVISOR", "USER"})
    @GetMapping("/{companyId}/{id}")
    public ResponseEntity<ApiResponse<AreaResponse>> getAreaById(@PathVariable final Long companyId,
                                                                 @PathVariable final Long id) {
        try {
            return areaService.getAreaById(companyId, id)
                    .map(areaResponse -> ResponseEntity.ok(new ApiResponse<>(true, MessageConstants.AREA_FOUND, areaResponse)))
                    .orElse(new ResponseEntity<>(new ApiResponse<>(false, MessageConstants.AREA_NOT_FOUND, null), HttpStatus.NOT_FOUND));
        } catch (Exception e) {
            e.printStackTrace();
            return new ResponseEntity<>(new ApiResponse<>(false, MessageConstants.ERROR_OCCURRED, null), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @SecureEndpoint(roles = {"ADMIN", "SUPERVISOR"})
    @PostMapping("/{companyId}/create")
    public ResponseEntity<ApiResponse<AreaResponse>> createArea(@PathVariable final Long companyId,
                                                                @RequestBody final AreaRequest areaRequest) {
        try {
            AreaResponse areaResponse = areaService.createArea(companyId, areaRequest);
            return new ResponseEntity<>(new ApiResponse<>(true, MessageConstants.AREA_CREATE_SUCCESS, areaResponse), HttpStatus.CREATED);
        } catch (Exception e) {
            e.printStackTrace();
            return new ResponseEntity<>(new ApiResponse<>(false, MessageConstants.AREA_CREATE_FAILURE, null), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @SecureEndpoint(roles = {"ADMIN", "SUPERVISOR"})
    @PutMapping("/{companyId}/{id}/update")
    public ResponseEntity<ApiResponse<AreaResponse>> updateArea(@PathVariable final Long companyId,
                                                                @PathVariable final Long id,
                                                                @RequestBody final AreaRequest areaRequest) {
        try {
            AreaResponse areaResponse = areaService.updateArea(companyId, id, areaRequest);
            return ResponseEntity.ok(new ApiResponse<>(true, MessageConstants.AREA_UPDATE_SUCCESS, areaResponse));
        } catch (IllegalArgumentException e) {
            return new ResponseEntity<>(new ApiResponse<>(false, MessageConstants.AREA_NOT_FOUND, null), HttpStatus.NOT_FOUND);
        } catch (Exception e) {
            e.printStackTrace();
            return new ResponseEntity<>(new ApiResponse<>(false, MessageConstants.ERROR_OCCURRED, null), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @SecureEndpoint(roles = {"ADMIN"})
    @DeleteMapping("/{companyId}/{id}/delete")
    public ResponseEntity<ApiResponse<AreaResponse>> deleteArea(@PathVariable final Long companyId,
                                                                @PathVariable final Long id) {
        try {
            AreaResponse areaResponse = areaService.deleteArea(companyId, id);
            return ResponseEntity.ok(new ApiResponse<>(true, MessageConstants.AREA_DELETE_SUCCESS, areaResponse));
        } catch (IllegalArgumentException e) {
            return new ResponseEntity<>(new ApiResponse<>(false, MessageConstants.AREA_NOT_FOUND, null), HttpStatus.NOT_FOUND);
        } catch (Exception e) {
            e.printStackTrace();
            return new ResponseEntity<>(new ApiResponse<>(false, MessageConstants.ERROR_OCCURRED, null), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
}
