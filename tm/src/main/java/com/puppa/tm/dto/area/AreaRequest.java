package com.puppa.tm.dto.area;

import com.fasterxml.jackson.databind.PropertyNamingStrategies;
import com.fasterxml.jackson.databind.annotation.JsonNaming;
import lombok.Data;

@Data
@JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
public class AreaRequest {
    // Getters and Setters
    private String name;
    private Long floorId;
}

