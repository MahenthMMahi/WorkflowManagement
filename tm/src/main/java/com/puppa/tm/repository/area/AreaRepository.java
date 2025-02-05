package com.puppa.tm.repository.area;

import com.puppa.tm.entity.area.Area;
import com.puppa.tm.entity.floor.Floor;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface AreaRepository extends JpaRepository<Area, Long> {

    /**
     * Find all non-deleted areas for a specific company.
     */
    @Query("SELECT a FROM Area a WHERE a.isDeleted = false AND a.floor.building.company.id = :companyId")
    List<Area> findByIsDeletedFalseAndFloorBuildingCompanyId(@Param("companyId") Long companyId);

    /**
     * Find all non-deleted areas for a specific floor.
     */
    List<Area> findByFloorAndIsDeletedFalse(Floor floor);

    /**
     * Find a non-deleted area by its ID and company ID.
     */
    @Query("SELECT a FROM Area a WHERE a.id = :id AND a.isDeleted = false AND a.floor.building.company.id = :companyId")
    Optional<Area> findByIdAndIsDeletedFalseAndFloorBuildingCompanyId(@Param("id") Long id,
                                                                      @Param("companyId") Long companyId);

    /**
     * Find the maximum area code for a specific floor within a range.
     */
    @Query("SELECT MAX(a.areaCode) FROM Area a WHERE a.floor.floorCode = :floorCode " +
            "AND a.areaCode BETWEEN :startCode AND :endCode AND a.isDeleted = false")
    Integer findMaxAreaCodeInRange(@Param("floorCode") Integer floorCode,
                                   @Param("startCode") Integer startCode,
                                   @Param("endCode") Integer endCode);
}
