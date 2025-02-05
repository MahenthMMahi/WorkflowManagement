package com.puppa.tm.entity.workflow;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.puppa.tm.entity.company.Company;
import jakarta.persistence.*;
import lombok.Data;
import org.hibernate.annotations.Type;

import java.util.List;

@Entity
@Table(name = "workflows")
@Data
public class Workflow {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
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

    @JsonIgnore  // Ignore this field to prevent infinite recursion
    private List<Workflow> workflows;

    @OneToMany(mappedBy = "workflow", cascade = CascadeType.ALL)
    private List<WorkflowStep> workflowSteps;

    @ManyToOne
    @JoinColumn(name = "company_id", nullable = false)
    private Company company;

    @Column(name = "is_deleted", nullable = false)
    private Boolean isDeleted = false;
}
