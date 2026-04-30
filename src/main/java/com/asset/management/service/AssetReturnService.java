package com.asset.management.service;

import com.asset.management.entity.Asset;
import com.asset.management.entity.AssetReturn;
import com.asset.management.entity.User;
import com.asset.management.repository.AssetReturnRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
public class AssetReturnService {
    @Autowired
    private AssetReturnRepository assetReturnRepository;

    @Autowired
    private AssetService assetService;

    public List<AssetReturn> findAll() {
        return assetReturnRepository.findAll();
    }

    public AssetReturn findById(Long id) {
        return assetReturnRepository.findById(id).orElse(null);
    }

    public List<AssetReturn> findByStatus(String status) {
        return assetReturnRepository.findByStatus(status);
    }

    public List<AssetReturn> search(String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) {
            return assetReturnRepository.findAll();
        }
        return assetReturnRepository.search(keyword.trim());
    }

    @Transactional
    public AssetReturn save(AssetReturn assetReturn) {
        return assetReturnRepository.save(assetReturn);
    }

    public void delete(Long id) {
        assetReturnRepository.deleteById(id);
    }

    @Transactional
    public void approve(Long id, User approver) {
        AssetReturn assetReturn = assetReturnRepository.findById(id).orElse(null);
        if (assetReturn != null && "PENDING".equals(assetReturn.getStatus())) {
            assetReturn.setStatus("APPROVED");
            assetReturn.setApprover(approver);
            assetReturn.setApprovalDate(LocalDate.now());

            // 归还资产，增加库存
            Asset asset = assetReturn.getAsset();
            if (asset != null) {
                asset.setQuantity(asset.getQuantity() + assetReturn.getQuantity());
                assetService.save(asset);
            }

            assetReturnRepository.save(assetReturn);
        }
    }

    public void reject(Long id, User approver) {
        AssetReturn assetReturn = assetReturnRepository.findById(id).orElse(null);
        if (assetReturn != null && "PENDING".equals(assetReturn.getStatus())) {
            assetReturn.setStatus("REJECTED");
            assetReturn.setApprover(approver);
            assetReturn.setApprovalDate(LocalDate.now());
            assetReturnRepository.save(assetReturn);
        }
    }
}
