package com.puppa.tm.repository.building;

import com.puppa.tm.entity.building.Building;
import com.puppa.tm.entity.company.Company;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface BuildingRepository extends JpaRepository<Building, Long> {

    List<Building> findByIsDeletedFalse();

    List<Building> findByCompanyAndIsDeletedFalse(final Company company);

    Optional<Building> findByIdAndIsDeletedFalse(final Long id);

    // Find the maximum building code for a company, excluding soft-deleted records
    @Query("SELECT MAX(b.buildingCode) FROM Building b WHERE b.company.id = :companyId AND b.isDeleted = false")
    Integer findMaxBuildingCodeByCompanyId(@Param("companyId") final Long companyId);

}
