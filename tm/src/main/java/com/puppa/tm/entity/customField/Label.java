package com.puppa.tm.entity.customField;

import com.puppa.tm.entity.company.Company;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "custom_field_labels")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Label {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String name;

    @ManyToOne
    @JoinColumn(name = "field_type_id", nullable = false)
    private FieldType fieldType;

    @ManyToOne
    @JoinColumn(name = "company_id", nullable = false)
    private Company company;
}
