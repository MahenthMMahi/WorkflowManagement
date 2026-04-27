package com.puppa.tm.dto.assignee;

import com.puppa.tm.dto.area.AreaResponse;
import com.puppa.tm.dto.company.CompanyResponse;
import com.puppa.tm.utility.assignee.AssigneeStatus;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class AssigneeResponse {
    private Long id;
    private String name;
    private String username;
    private String email;
    private String phone;
    private String gender;
    private AreaResponse homeLocation;
    private CompanyResponse company;
    private AssigneeStatus status;
    private Integer workLoadIndex;
    private boolean active;
    private LocalDateTime lastLoginAt;
    private String createdBy;
    private String updatedBy;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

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
