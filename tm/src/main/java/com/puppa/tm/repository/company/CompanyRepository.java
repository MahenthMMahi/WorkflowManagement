package com.puppa.tm.repository.company;

import com.puppa.tm.entity.company.Company;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CompanyRepository  extends JpaRepository<Company, Long> {
    // Retrieve all companies where isDeleted is false
    List<Company> findByIsDeletedFalse();

    // Retrieve a single company by ID where isDeleted is false
    Optional<Company> findByIdAndIsDeletedFalse(Long id);
}
