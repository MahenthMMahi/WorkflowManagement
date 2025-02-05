package com.puppa.tm.repository.building;

import com.puppa.tm.entity.building.Building;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface BuildingRepository extends JpaRepository<Building, Long> {

    /**
     * Find all non-deleted buildings.
     */
    List<Building> findByIsDeletedFalse();

    /**
     * Find all non-deleted buildings within a specific company.
     */
    List<Building> findByIsDeletedFalseAndCompanyId(Long companyId);

    /**
     * Find a non-deleted building by ID and company ID.
     */
    Optional<Building> findByIdAndIsDeletedFalseAndCompanyId(Long id, Long companyId);

    /**
     * Find a non-deleted building by its code and company ID.
     */
    Optional<Building> findByBuildingCodeAndIsDeletedFalseAndCompanyId(Integer buildingCode, Long companyId);

    /**
     * Check if a building exists by name within a company and is not deleted.
     */
    boolean existsByNameAndIsDeletedFalseAndCompanyId(String name, Long companyId);

    /**
     * Fetch all buildings by name within a company and ensure they are not deleted.
     */
    List<Building> findByNameAndIsDeletedFalseAndCompanyId(String name, Long companyId);

    /**
     * Find the maximum building code for a specific company, excluding deleted buildings.
     */
    @Query("SELECT MAX(b.buildingCode) FROM Building b WHERE b.company.id = :companyId AND b.isDeleted = false")
    Integer findMaxBuildingCodeByCompanyId(@Param("companyId") Long companyId);

    /**
     * Fetch a building by name and company ID, excluding deleted entries.
     */
    @Query("SELECT b FROM Building b WHERE b.company.id = :companyId AND b.name = :name AND b.isDeleted = false")
    Optional<Building> findBuildingByNameAndCompanyId(@Param("companyId") Long companyId, @Param("name") String name);

    Optional<Building> findByIdAndIsDeletedFalse(Long buildingId);
}
