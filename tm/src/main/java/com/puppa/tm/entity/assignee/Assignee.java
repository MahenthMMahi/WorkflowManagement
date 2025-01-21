package com.puppa.tm.entity.assignee;

import com.puppa.tm.entity.area.Area;
import com.puppa.tm.entity.company.Company;
import jakarta.persistence.*;
import lombok.Data;

@Data
@Entity
@Table(name = "assignees")
public class Assignee {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false)
    private String phone;

    private String gender;

    @ManyToOne
    @JoinColumn(name = "home_location", nullable = false) // Reference the `Area` entity
    private Area homeLocation;

    @ManyToOne
    @JoinColumn(name = "company_id", nullable = false) // Reference the `Company` entity
    private Company company;

    @Column(nullable = false)
    private Boolean isDeleted = false;
}
