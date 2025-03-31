package com.puppa.tm.repository.customField;

import com.puppa.tm.entity.customField.Item;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ItemRepository extends JpaRepository<Item, Long> {

    // Find items by companyId
    List<Item> findByCompanyId(Long companyId);

    // Find items by workflowId
    List<Item> findByWorkflowId(Long workflowId);

    // Find items by labelId
    List<Item> findByLabelId(Long labelId);

    // Paginated query to find items by companyId
    Page<Item> findByCompanyId(Long companyId, Pageable pageable);

    // Find items by companyId and workflowId
    List<Item> findByCompanyIdAndWorkflowId(Long companyId, Long workflowId);

    // Find items by companyId and labelId (keep this one)
    List<Item> findByCompanyIdAndLabelId(Long companyId, Long labelId);

    // Additional useful methods
    List<Item> findByWorkflowIdAndLabelId(Long workflowId, Long labelId);
    boolean existsByCompanyIdAndLabelId(Long companyId, Long labelId);
    boolean existsByWorkflowId(Long workflowId);
}