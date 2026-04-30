package com.asset.management.repository;

import com.asset.management.entity.AssetReturn;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface AssetReturnRepository extends JpaRepository<AssetReturn, Long> {
    List<AssetReturn> findByStatus(String status);
    List<AssetReturn> findByReturnerId(Long returnerId);
    List<AssetReturn> findByAssetId(Long assetId);

    @Query("SELECT ar FROM AssetReturn ar WHERE " +
           "LOWER(ar.asset.name) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(ar.reason) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(ar.returner.name) LIKE LOWER(CONCAT('%', :keyword, '%'))")
    List<AssetReturn> search(@Param("keyword") String keyword);
}
