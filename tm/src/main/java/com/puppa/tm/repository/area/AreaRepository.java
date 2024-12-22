package com.puppa.tm.repository.area;

import com.puppa.tm.entity.area.Area;
import com.puppa.tm.entity.floor.Floor;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface AreaRepository extends JpaRepository<Area, Long> {
    List<Area> findByIsDeletedFalse();

    List<Area> findByFloorAndIsDeletedFalse(Floor floor);

    Optional<Area> findByIdAndIsDeletedFalse(Long id);

    @Query("SELECT MAX(a.areaCode) FROM Area a WHERE a.floor.floorCode = :floorCode " +
            "AND a.areaCode BETWEEN :startCode AND :endCode AND " +
            "a.isDeleted = false")
    Integer findMaxAreaCodeInRange(@Param("floorCode") final Integer floorCode,
                                   @Param("startCode") final Integer startCode,
                                   @Param("endCode") final Integer endCode);

}

