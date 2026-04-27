package com.puppa.tm.dto.assignee;

import com.fasterxml.jackson.databind.PropertyNamingStrategies;
import com.fasterxml.jackson.databind.annotation.JsonNaming;
import lombok.Data;

@Data
@JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
public class AssigneeRequest {
    private String name;
    private String username;
    private String password;
    private String confirmPassword;
    private String email;
    private String phone;
    private String gender;
    private Long homeLocation;

}
