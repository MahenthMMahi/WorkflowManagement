package com.puppa.tm.entity.floor;

import com.puppa.tm.entity.building.Building;
import com.puppa.tm.entity.company.Company;
import jakarta.persistence.*;
import lombok.Data;

@Entity
@Data
@Table(name = "floors")
public class Floor {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;

    private Integer floorCode;

    @ManyToOne
    @JoinColumn(name = "building_id", nullable = false)
    private Building building;

    private Boolean isDeleted = false;

    @ManyToOne
    @JoinColumn(name = "company_id", nullable = false)
    private Company company;
}
