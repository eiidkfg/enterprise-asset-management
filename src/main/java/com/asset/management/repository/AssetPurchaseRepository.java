package com.asset.management.repository;

import com.asset.management.entity.AssetPurchase;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface AssetPurchaseRepository extends JpaRepository<AssetPurchase, Long> {
    List<AssetPurchase> findByStatus(String status);
    List<AssetPurchase> findByApplicantId(Long applicantId);
    List<AssetPurchase> findByApproverId(Long approverId);

    @Query("SELECT ap FROM AssetPurchase ap WHERE " +
           "LOWER(ap.assetName) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(ap.supplier) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(ap.applicant.name) LIKE LOWER(CONCAT('%', :keyword, '%'))")
    List<AssetPurchase> search(@Param("keyword") String keyword);
}
