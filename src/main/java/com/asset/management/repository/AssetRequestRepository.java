package com.asset.management.repository;

import com.asset.management.entity.AssetRequest;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface AssetRequestRepository extends JpaRepository<AssetRequest, Long> {
    List<AssetRequest> findByUserId(Long userId);
    List<AssetRequest> findByStatus(String status);
    List<AssetRequest> findByApproverId(Long approverId);
    List<AssetRequest> findByAssetId(Long assetId);

    @Query("SELECT ar FROM AssetRequest ar WHERE " +
           "LOWER(ar.purpose) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(ar.asset.name) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(ar.user.name) LIKE LOWER(CONCAT('%', :keyword, '%'))")
    List<AssetRequest> search(@Param("keyword") String keyword);
}