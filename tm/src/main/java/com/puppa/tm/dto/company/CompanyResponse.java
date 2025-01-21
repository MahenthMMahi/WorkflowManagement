package com.puppa.tm.dto.company;

import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
public class CompanyResponse {
    private Long id;
    private String name;
    private String address;
    private String email;
    private String phone;

    public CompanyResponse(final Long id, final String name,
                           final String address, final String email,
                           final String phone) {
        this.id = id;
        this.name = name;
        this.address = address;
        this.email = email;
        this.phone = phone;
    }
}

