package com.asset.management.repository;

import com.asset.management.entity.AssetReceive;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface AssetReceiveRepository extends JpaRepository<AssetReceive, Long> {
    List<AssetReceive> findByStatus(String status);
    List<AssetReceive> findByReceiverId(Long receiverId);
    List<AssetReceive> findByAssetId(Long assetId);

    @Query("SELECT ar FROM AssetReceive ar WHERE " +
           "LOWER(ar.asset.name) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(ar.purpose) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(ar.receiver.name) LIKE LOWER(CONCAT('%', :keyword, '%'))")
    List<AssetReceive> search(@Param("keyword") String keyword);

    // 查询用户已批准的领用记录（用于归还时选择）
    @Query("SELECT ar FROM AssetReceive ar WHERE ar.receiver.id = :receiverId AND ar.status = 'APPROVED'")
    List<AssetReceive> findApprovedByReceiverId(@Param("receiverId") Long receiverId);
}
