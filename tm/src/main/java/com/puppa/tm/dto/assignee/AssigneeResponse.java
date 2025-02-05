package com.puppa.tm.dto.assignee;

import com.puppa.tm.dto.area.AreaResponse;
import com.puppa.tm.dto.company.CompanyResponse;
import lombok.Data;

@Data
public class AssigneeResponse {
    private Long id;
    private String name;
    private String phone;
    private String gender;
    private AreaResponse homeLocation;
    private CompanyResponse company;

    public AssigneeResponse() {
    }

    public AssigneeResponse(final Long id, final String name, final String phone, final String gender,
                            final AreaResponse homeLocation, final CompanyResponse company) {
        this.id = id;
        this.name = name;
        this.phone = phone;
        this.gender = gender;
        this.homeLocation = homeLocation;
        this.company = company;
    }
}
