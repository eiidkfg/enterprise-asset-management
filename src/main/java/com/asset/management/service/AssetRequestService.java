package com.asset.management.service;

import com.asset.management.entity.Asset;
import com.asset.management.entity.AssetRequest;
import com.asset.management.entity.User;
import com.asset.management.repository.AssetRequestRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;

@Service
public class AssetRequestService {
    @Autowired
    private AssetRequestRepository assetRequestRepository;

    @Autowired
    private AssetService assetService;

    public List<AssetRequest> findAll() {
        return assetRequestRepository.findAll();
    }

    public AssetRequest findById(Long id) {
        return assetRequestRepository.findById(id).orElse(null);
    }

    public List<AssetRequest> findByUserId(Long userId) {
        return assetRequestRepository.findByUserId(userId);
    }

    public List<AssetRequest> findByStatus(String status) {
        return assetRequestRepository.findByStatus(status);
    }

    public List<AssetRequest> findByApproverId(Long approverId) {
        return assetRequestRepository.findByApproverId(approverId);
    }

    public AssetRequest save(AssetRequest assetRequest) {
        return assetRequestRepository.save(assetRequest);
    }

    public void delete(Long id) {
        assetRequestRepository.deleteById(id);
    }

    public List<AssetRequest> search(String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) {
            return assetRequestRepository.findAll();
        }
        return assetRequestRepository.search(keyword.trim());
    }

    public void approve(Long id, User approver) {
        AssetRequest request = assetRequestRepository.findById(id).orElse(null);
        if (request != null && "PENDING".equals(request.getStatus())) {
            request.setStatus("APPROVED");
            request.setApprover(approver);
            request.setApprovalDate(new Date());

            // 减少资产数量
            if (request.getAsset() != null) {
                Asset asset = request.getAsset();
                int newQuantity = asset.getQuantity() - request.getQuantity();
                if (newQuantity < 0) {
                    newQuantity = 0;
                }
                asset.setQuantity(newQuantity);
                assetService.save(asset);
            }

            assetRequestRepository.save(request);
        }
    }

    public void reject(Long id, User approver) {
        AssetRequest request = assetRequestRepository.findById(id).orElse(null);
        if (request != null && "PENDING".equals(request.getStatus())) {
            request.setStatus("REJECTED");
            request.setApprover(approver);
            request.setApprovalDate(new Date());
            assetRequestRepository.save(request);
        }
    }
}