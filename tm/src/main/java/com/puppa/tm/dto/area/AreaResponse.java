package com.puppa.tm.dto.area;

import com.puppa.tm.dto.building.BuildingResponse;
import com.puppa.tm.dto.company.CompanyResponse;
import com.puppa.tm.dto.floor.FloorResponse;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class AreaResponse {
    private Long id;
    private String name;
    private Integer areaCode;
    private CompanyResponse company;
    private BuildingResponse building;
    private FloorResponse floor;

    public AreaResponse(final Long id, final String name, final Integer areaCode,
                        final CompanyResponse companyResponse, final BuildingResponse buildingResponse,
                        final FloorResponse floorResponse) {
        this.id = id;
        this.name =  name;
        this.areaCode = areaCode;
        this.company = companyResponse;
        this.building = buildingResponse;
        this.floor = floorResponse;
    }
}
