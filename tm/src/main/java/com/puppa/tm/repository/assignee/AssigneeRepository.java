package com.puppa.tm.repository.assignee;

import com.puppa.tm.entity.assignee.Assignee;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface AssigneeRepository extends JpaRepository<Assignee, Long> {

    /**
     * Find all non-deleted assignees for a specific company.
     */
    List<Assignee> findByIsDeletedFalseAndCompanyId(Long companyId);

    /**
     * Find a specific non-deleted assignee by ID and company ID.
     */
    Optional<Assignee> findByIdAndIsDeletedFalseAndCompanyId(Long id, Long companyId);

    Optional<Assignee> findByUsernameAndIsDeletedFalse(String username);

    Optional<Assignee> findByEmailAndIsDeletedFalse(String email);

    boolean existsByUsernameAndIsDeletedFalse(String username);

    boolean existsByEmailAndIsDeletedFalse(String email);
}
