package com.puppa.tm.entity.workflow;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.databind.JsonNode;
import com.vladmihalcea.hibernate.type.json.JsonType;
import jakarta.persistence.*;
import lombok.Data;
import org.hibernate.annotations.Type;

@Entity
@Table(name = "workflow_steps")
@Data
public class WorkflowStep {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "step_name", nullable = false)
    private String stepName;

    @Column(name = "step_icon")
    private String stepIcon;

    @Column(nullable = false)
    private int eta; // Estimated Time of Arrival in minutes

    @Column(name = "notification_alert_time")
    private int notificationAlertTime; // Timeout in minutes

    @Column(name = "step_position", nullable = false)
    private String stepPosition; // Indicates the step position: "initial", "middle", or "final"

    @Type(JsonType.class) // Hibernate Types for JSON mapping
    @Column(columnDefinition = "jsonb") // Use `jsonb` type for PostgreSQL
    private JsonNode coOrdinates;

    @ManyToOne
    @JsonIgnore // Prevents recursive serialization
    private Workflow workflow;
}
