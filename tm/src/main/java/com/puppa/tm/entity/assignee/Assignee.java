package com.puppa.tm.entity.assignee;

import com.puppa.tm.entity.area.Area;
import com.puppa.tm.entity.company.Company;
import com.puppa.tm.entity.user.User;
import com.puppa.tm.utility.assignee.AssigneeStatus;
import jakarta.persistence.*;
import lombok.Data;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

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

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private AssigneeStatus status = AssigneeStatus.OFF_DUTY; // Default status

    @Column(nullable = false)
    private Integer workLoadIndex = 0; // Range 0-10

    @ManyToOne
    @JoinColumn(name = "created_by", nullable = false, updatable = false)
    private User createdBy;

    @ManyToOne
    @JoinColumn(name = "updated_by")
    private User updatedBy;

    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(nullable = false)
    private LocalDateTime updatedAt;

    @Column(nullable = false)
    private Boolean isDeleted = false;
}
