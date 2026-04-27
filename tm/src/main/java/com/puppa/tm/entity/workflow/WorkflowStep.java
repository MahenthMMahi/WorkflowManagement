package com.puppa.tm.entity.workflow;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "workflow_steps")
@Data
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class WorkflowStep {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @EqualsAndHashCode.Include
    private Long id;

    @Column(name = "name", nullable = false)
    private String name;

    @Column(name = "step_icon")
    private String stepIcon;

    @Column(nullable = false)
    private int eta; // Estimated Time of Arrival in minutes

    @Column(name = "notification_alert_time")
    private int notificationAlertTime; // Timeout in minutes

    @Column(name = "sort_order", nullable = false)
    private int sortOrder; // Position/ordering of the step in the workflow

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "workflow_id", nullable = false)
    @JsonIgnore // Prevents recursive serialization
    @ToString.Exclude
    private Workflow workflow;
    
    @Column(name = "is_deleted", nullable = false)
    private Boolean isDeleted = false;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
}
