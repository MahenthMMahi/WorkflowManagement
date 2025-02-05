package com.puppa.tm.repository.floor;


import com.puppa.tm.entity.building.Building;
import com.puppa.tm.entity.floor.Floor;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface FloorRepository extends JpaRepository<Floor, Long> {

    List<Floor> findByIsDeletedFalseAndBuildingCompanyId(Long companyId);

    Optional<Floor> findByIdAndIsDeletedFalseAndBuildingCompanyId(Long id, Long companyId);

    Optional<Floor> findByIdAndIsDeletedFalse(final Long id);
    @Query("SELECT MAX(f.floorCode) FROM Floor f WHERE f.building.id = :buildingId " +
            "AND f.floorCode BETWEEN :startFloorCode AND :endFloorCode " +
            "AND f.isDeleted = false")
    Integer findMaxFloorCodeInRange(@Param("buildingId") Long buildingId,
                                    @Param("startFloorCode") Integer startFloorCode,
                                    @Param("endFloorCode") Integer endFloorCode);





}

