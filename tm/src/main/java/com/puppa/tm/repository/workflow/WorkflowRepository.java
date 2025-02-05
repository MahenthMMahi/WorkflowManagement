package com.puppa.tm.repository.workflow;

import com.puppa.tm.entity.workflow.Workflow;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface WorkflowRepository extends JpaRepository<Workflow, Long> {

    List<Workflow> findByCompanyIdAndIsDeletedFalse(Long companyId);

    Optional<Workflow> findByIdAndCompanyIdAndIsDeletedFalse(Long id, Long companyId);

}