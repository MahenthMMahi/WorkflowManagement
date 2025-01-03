package com.puppa.tm.repository.assignee;

import com.puppa.tm.entity.assignee.Assignee;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface AssigneeRepository extends JpaRepository<Assignee, Long> {
    List<Assignee> findByIsDeletedFalse();
    Optional<Assignee> findByIdAndIsDeletedFalse(Long id);
}
