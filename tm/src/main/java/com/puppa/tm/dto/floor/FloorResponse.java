package com.puppa.tm.dto.floor;

import com.puppa.tm.dto.company.CompanyResponse;
import com.puppa.tm.dto.building.BuildingResponse;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class FloorResponse {

    private Long id;
    private String name;
    private Integer floorCode;
    private BuildingResponse building;
    private CompanyResponse company;

    public FloorResponse(final Long id, final String name, final Integer floorCode) {
        this.id = id;
        this.name = name;
        this.floorCode = floorCode;
    }

    public FloorResponse(final Long id, final String name, final Integer floorCode,
                         final  BuildingResponse buildingResponse, final CompanyResponse companyResponse) {
        this.id = id;
        this.name = name;
        this.floorCode = floorCode;
        this.building = buildingResponse;
        this.company = companyResponse;
    }
}

