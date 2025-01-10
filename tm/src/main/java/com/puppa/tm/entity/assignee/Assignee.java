package com.puppa.tm.entity.assignee;

import com.puppa.tm.entity.area.Area;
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
    @JoinColumn(name = "home_location", nullable = false) // Reference the `Location` entity
    private Area homeLocation;

    @Column(nullable = false)
    private Boolean isDeleted = false;
}
