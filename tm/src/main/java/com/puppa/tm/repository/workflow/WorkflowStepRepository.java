package com.puppa.tm.repository.workflow;

import com.puppa.tm.entity.workflow.WorkflowStep;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface WorkflowStepRepository extends JpaRepository<WorkflowStep, Long> {

    List<WorkflowStep> findByWorkflowIdAndIsDeletedFalseOrderBySortOrderAsc(Long workflowId);

    Optional<WorkflowStep> findByIdAndWorkflowIdAndIsDeletedFalse(Long id, Long workflowId);

    @Query("SELECT MAX(ws.sortOrder) FROM WorkflowStep ws WHERE ws.workflow.id = :workflowId AND ws.isDeleted = false")
    Integer findMaxSortOrderByWorkflowId(@Param("workflowId") Long workflowId);

    @Modifying
    @Query("UPDATE WorkflowStep ws SET ws.sortOrder = ws.sortOrder + 1 WHERE ws.workflow.id = :workflowId AND ws.sortOrder >= :startOrder AND ws.isDeleted = false")
    void incrementSortOrderFrom(@Param("workflowId") Long workflowId, @Param("startOrder") int startOrder);

    @Modifying
    @Query("UPDATE WorkflowStep ws SET ws.sortOrder = ws.sortOrder - 1 WHERE ws.workflow.id = :workflowId AND ws.sortOrder > :startOrder AND ws.isDeleted = false")
    void decrementSortOrderFrom(@Param("workflowId") Long workflowId, @Param("startOrder") int startOrder);
}
