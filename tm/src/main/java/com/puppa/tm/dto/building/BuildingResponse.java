package com.puppa.tm.dto.building;


import com.puppa.tm.dto.company.CompanyResponse;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class BuildingResponse {

    private Long id;
    private String name;
    private Integer buildingCode;
    private CompanyResponse companyResponse;

    public BuildingResponse(final Long id, final String name, final Integer buildingCode) {
        this.id = id;
        this.name =  name;
        this.buildingCode = buildingCode;
    }

    public BuildingResponse(final Long id, final String name, final Integer buildingCode, final CompanyResponse companyResponse) {
        this.id = id;
        this.name = name;
        this.buildingCode = buildingCode;
        this.companyResponse = companyResponse;
    }
}

