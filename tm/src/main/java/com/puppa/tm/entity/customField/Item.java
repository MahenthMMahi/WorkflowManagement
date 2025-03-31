package com.puppa.tm.entity.customField;

import com.puppa.tm.entity.company.Company;
import com.puppa.tm.entity.workflow.Workflow;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "custom_field_items")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Item {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String value;

    @ManyToOne
    @JoinColumn(name = "label_id", nullable = false)
    private Label label;

    @ManyToOne
    @JoinColumn(name = "company_id", nullable = false)
    private Company company;

    @ManyToOne  // Instead of just a Long field
    @JoinColumn(name = "workflow_id", nullable = false)
    private Workflow workflow;
}
