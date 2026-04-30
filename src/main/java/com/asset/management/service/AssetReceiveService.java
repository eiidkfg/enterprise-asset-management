package com.asset.management.service;

import com.asset.management.entity.Asset;
import com.asset.management.entity.AssetReceive;
import com.asset.management.entity.User;
import com.asset.management.repository.AssetReceiveRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
public class AssetReceiveService {
    @Autowired
    private AssetReceiveRepository assetReceiveRepository;

    @Autowired
    private AssetService assetService;

    public List<AssetReceive> findAll() {
        return assetReceiveRepository.findAll();
    }

    public AssetReceive findById(Long id) {
        return assetReceiveRepository.findById(id).orElse(null);
    }

    public List<AssetReceive> findByStatus(String status) {
        return assetReceiveRepository.findByStatus(status);
    }

    public List<AssetReceive> search(String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) {
            return assetReceiveRepository.findAll();
        }
        return assetReceiveRepository.search(keyword.trim());
    }

    @Transactional
    public AssetReceive save(AssetReceive assetReceive) {
        return assetReceiveRepository.save(assetReceive);
    }

    public void delete(Long id) {
        assetReceiveRepository.deleteById(id);
    }

    @Transactional
    public void approve(Long id, User approver) {
        AssetReceive assetReceive = assetReceiveRepository.findById(id).orElse(null);
        if (assetReceive != null && "PENDING".equals(assetReceive.getStatus())) {
            assetReceive.setStatus("APPROVED");
            assetReceive.setApprover(approver);
            assetReceive.setApprovalDate(LocalDate.now());

            // 领用资产，减少库存
            Asset asset = assetReceive.getAsset();
            if (asset != null) {
                int newQuantity = asset.getQuantity() - assetReceive.getQuantity();
                if (newQuantity < 0) {
                    newQuantity = 0;
                }
                asset.setQuantity(newQuantity);
                assetService.save(asset);
            }

            assetReceiveRepository.save(assetReceive);
        }
    }

    public void reject(Long id, User approver) {
        AssetReceive assetReceive = assetReceiveRepository.findById(id).orElse(null);
        if (assetReceive != null && "PENDING".equals(assetReceive.getStatus())) {
            assetReceive.setStatus("REJECTED");
            assetReceive.setApprover(approver);
            assetReceive.setApprovalDate(LocalDate.now());
            assetReceiveRepository.save(assetReceive);
        }
    }

    // 查询用户已批准的领用记录
    public List<AssetReceive> findApprovedByReceiverId(Long receiverId) {
        return assetReceiveRepository.findApprovedByReceiverId(receiverId);
    }
}
