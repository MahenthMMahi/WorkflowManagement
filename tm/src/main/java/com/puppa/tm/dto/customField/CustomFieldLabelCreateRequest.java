package com.puppa.tm.dto.customField;

import com.fasterxml.jackson.databind.PropertyNamingStrategies;
import com.fasterxml.jackson.databind.annotation.JsonNaming;
import lombok.Data;

@Data
@JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
public class CustomFieldLabelCreateRequest {
    private String name;
    private Long fieldTypeId;
    private Long companyId;
}
