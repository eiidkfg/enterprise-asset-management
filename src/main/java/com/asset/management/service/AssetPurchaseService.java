package com.asset.management.service;

import com.asset.management.entity.Asset;
import com.asset.management.entity.AssetPurchase;
import com.asset.management.entity.User;
import com.asset.management.repository.AssetPurchaseRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
public class AssetPurchaseService {
    @Autowired
    private AssetPurchaseRepository assetPurchaseRepository;

    @Autowired
    private AssetService assetService;

    public List<AssetPurchase> findAll() {
        return assetPurchaseRepository.findAll();
    }

    public AssetPurchase findById(Long id) {
        return assetPurchaseRepository.findById(id).orElse(null);
    }

    public List<AssetPurchase> findByStatus(String status) {
        return assetPurchaseRepository.findByStatus(status);
    }

    public List<AssetPurchase> search(String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) {
            return assetPurchaseRepository.findAll();
        }
        return assetPurchaseRepository.search(keyword.trim());
    }

    public AssetPurchase save(AssetPurchase purchase) {
        // 自动计算总价
        purchase.setTotalPrice(purchase.getQuantity() * purchase.getUnitPrice());
        return assetPurchaseRepository.save(purchase);
    }

    public void delete(Long id) {
        assetPurchaseRepository.deleteById(id);
    }

    public void approve(Long id, User approver) {
        AssetPurchase purchase = assetPurchaseRepository.findById(id).orElse(null);
        if (purchase != null && "PENDING".equals(purchase.getStatus())) {
            purchase.setStatus("APPROVED");
            purchase.setApprover(approver);
            assetPurchaseRepository.save(purchase);
        }
    }

    public void reject(Long id, User approver) {
        AssetPurchase purchase = assetPurchaseRepository.findById(id).orElse(null);
        if (purchase != null && "PENDING".equals(purchase.getStatus())) {
            purchase.setStatus("REJECTED");
            purchase.setApprover(approver);
            assetPurchaseRepository.save(purchase);
        }
    }

    @Transactional
    public void complete(Long id) {
        AssetPurchase purchase = assetPurchaseRepository.findById(id).orElse(null);
        if (purchase != null && "APPROVED".equals(purchase.getStatus())) {
            purchase.setStatus("COMPLETED");
            assetPurchaseRepository.save(purchase);

            // 查找是否已存在相同名称和型号的资产
            Asset existingAsset = assetService.findByCode(purchase.getAssetName() + "-" + purchase.getModel());
            
            if (existingAsset != null) {
                // 更新现有资产库存
                existingAsset.setQuantity(existingAsset.getQuantity() + purchase.getQuantity());
                existingAsset.setValue(purchase.getUnitPrice());
                assetService.save(existingAsset);
            } else {
                // 创建新资产，使用自动生成的唯一编码
                Asset newAsset = new Asset();
                newAsset.setName(purchase.getAssetName());
                newAsset.setType(purchase.getAssetType());
                newAsset.setModel(purchase.getModel());
                // 编码由 AssetService.save() 自动生成
                newAsset.setQuantity(purchase.getQuantity());
                newAsset.setValue(purchase.getUnitPrice());
                newAsset.setStatus("闲置");
                newAsset.setPurchaseDate(LocalDate.now());
                assetService.save(newAsset);
            }
        }
    }
}
