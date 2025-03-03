package com.puppa.tm.repository.customField;

import com.puppa.tm.entity.company.Company;
import com.puppa.tm.entity.customField.Label;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface LabelRepository extends JpaRepository<Label, Long> {
    List<Label> findByCompanyId(Long companyId);

    @Query("SELECT l FROM Label l WHERE l.company = :company ORDER BY l.id DESC")
    List<Label> findLatestLabelsByCompany(@Param("company") Company company);
}
