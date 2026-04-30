package com.asset.management.repository;

import com.asset.management.entity.Asset;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface AssetRepository extends JpaRepository<Asset, Long> {
    List<Asset> findByDepartmentId(Long departmentId);
    List<Asset> findByUserId(Long userId);
    List<Asset> findByStatus(String status);
    Asset findByCode(String code);

    @Query("SELECT a FROM Asset a WHERE " +
           "LOWER(a.name) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(a.code) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(a.type) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(a.model) LIKE LOWER(CONCAT('%', :keyword, '%'))")
    List<Asset> search(@Param("keyword") String keyword);

    @Query("SELECT MAX(a.id) FROM Asset a")
    Long findMaxId();
}