package com.puppa.tm.controller.area;

import com.puppa.tm.dto.common.ApiResponse;
import com.puppa.tm.dto.area.AreaRequest;
import com.puppa.tm.entity.area.Area;
import com.puppa.tm.service.area.AreaService;
import com.puppa.tm.utility.constants.MessageConstants;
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

    @GetMapping
    public ResponseEntity<ApiResponse<List<Area>>> getAllAreas() {
        try {
            List<Area> areas = areaService.getAllAreas();
            return ResponseEntity.ok(new ApiResponse<>(
                    true, MessageConstants.AREA_FETCH_SUCCESS, areas
            ));
        } catch (Exception e) {
            e.printStackTrace();
            return new ResponseEntity<>(new ApiResponse<>(
                    false, MessageConstants.AREA_FETCH_FAILURE, null
            ), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<Area>> getAreaById(@PathVariable final Long id) {
        try {
            return areaService.getAreaById(id)
                    .map(area -> ResponseEntity.ok(new ApiResponse<>(
                            true, MessageConstants.AREA_FOUND, area
                    )))
                    .orElse(new ResponseEntity<>(new ApiResponse<>(
                            false, MessageConstants.AREA_NOT_FOUND, null
                    ), HttpStatus.NOT_FOUND));
        } catch (Exception e) {
            e.printStackTrace();
            return new ResponseEntity<>(new ApiResponse<>(
                    false, MessageConstants.ERROR_OCCURRED, null
            ), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @PostMapping
    public ResponseEntity<ApiResponse<Area>> createArea(@RequestBody final AreaRequest areaRequest) {
        try {
            Area createdArea = areaService.createArea(areaRequest);
            return new ResponseEntity<>(new ApiResponse<>(
                    true, MessageConstants.AREA_CREATE_SUCCESS, createdArea
            ), HttpStatus.CREATED);
        } catch (Exception e) {
            e.printStackTrace();
            return new ResponseEntity<>(new ApiResponse<>(
                    false, MessageConstants.AREA_CREATE_FAILURE, null
            ), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<Area>> updateArea(@PathVariable final Long id,
                                                        @RequestBody final AreaRequest areaRequest) {
        try {
            Area updatedArea = areaService.updateArea(id, areaRequest);
            return ResponseEntity.ok(new ApiResponse<>(
                    true, MessageConstants.AREA_UPDATE_SUCCESS, updatedArea
            ));
        } catch (IllegalArgumentException e) {
            return new ResponseEntity<>(new ApiResponse<>(
                    false, MessageConstants.AREA_NOT_FOUND, null
            ), HttpStatus.NOT_FOUND);
        } catch (Exception e) {
            e.printStackTrace();
            return new ResponseEntity<>(new ApiResponse<>(
                    false, MessageConstants.ERROR_OCCURRED, null
            ), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Area>> deleteArea(@PathVariable final Long id) {
        try {
            Area deletedArea = areaService.deleteArea(id);
            return ResponseEntity.ok(new ApiResponse<>(
                    true, MessageConstants.AREA_DELETE_SUCCESS, deletedArea
            ));
        } catch (IllegalArgumentException e) {
            return new ResponseEntity<>(new ApiResponse<>(
                    false, MessageConstants.AREA_NOT_FOUND, null
            ), HttpStatus.NOT_FOUND);
        } catch (Exception e) {
            e.printStackTrace();
            return new ResponseEntity<>(new ApiResponse<>(
                    false, MessageConstants.ERROR_OCCURRED, null
            ), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
}
