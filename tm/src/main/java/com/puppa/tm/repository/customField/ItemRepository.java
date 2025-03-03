package com.puppa.tm.repository.customField;

import com.puppa.tm.entity.customField.Item;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ItemRepository extends JpaRepository<Item, Long> {
    List<Item> findByCompanyId(Long companyId);
}
