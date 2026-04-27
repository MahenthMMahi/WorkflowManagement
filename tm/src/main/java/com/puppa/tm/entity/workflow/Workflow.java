package com.puppa.tm.entity.workflow;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.databind.JsonNode;
import com.puppa.tm.entity.company.Company;
import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.annotations.UpdateTimestamp;
import org.hibernate.type.SqlTypes;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "workflows")
@Data
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class Workflow {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @EqualsAndHashCode.Include
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(name = "workflow_icon")
    private String workflowIcon;

    @Column(name = "auto_assignment")
    private boolean autoAssignment;

    @Column(name = "clubbed_with_workflows")
    private boolean clubbedWithOtherWorkflows;


    @ManyToMany
    @JoinTable(
            name = "associated_workflows",
            joinColumns = @JoinColumn(name = "workflow_id"),
            inverseJoinColumns = @JoinColumn(name = "associated_workflow_id")
    )
    @ToString.Exclude
    @JsonIgnore
    private List<Workflow> workflows = new ArrayList<>();

    @OneToMany(mappedBy = "workflow", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("sortOrder ASC")
    @ToString.Exclude
    private List<WorkflowStep> workflowSteps = new ArrayList<>();

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "company_id", nullable = false)
    @ToString.Exclude
    private Company company;

    @Column(name = "is_deleted", nullable = false)
    private Boolean isDeleted = false;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    // Helper methods for bidirectional associations
    public void addAssociatedWorkflow(Workflow workflow) {
        if (!this.workflows.contains(workflow)) {
            this.workflows.add(workflow);
            workflow.getWorkflows().add(this);
        }
    }

    public void removeAssociatedWorkflow(Workflow workflow) {
        if (this.workflows.contains(workflow)) {
            this.workflows.remove(workflow);
            workflow.getWorkflows().remove(this);
        }
    }

    public void addWorkflowStep(WorkflowStep step) {
        workflowSteps.add(step);
        step.setWorkflow(this);
    }

    public void removeWorkflowStep(WorkflowStep step) {
        workflowSteps.remove(step);
        step.setWorkflow(null);
    }
}
