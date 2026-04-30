package com.asset.management.service;

import com.asset.management.entity.Asset;
import com.asset.management.entity.AssetRequest;
import com.asset.management.repository.AssetRepository;
import com.asset.management.repository.AssetRequestRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class AssetService {
    @Autowired
    private AssetRepository assetRepository;

    @Autowired
    private AssetRequestRepository assetRequestRepository;

    public List<Asset> findAll() {
        return assetRepository.findAll();
    }

    public Asset findById(Long id) {
        return assetRepository.findById(id).orElse(null);
    }

    public List<Asset> findByDepartmentId(Long departmentId) {
        return assetRepository.findByDepartmentId(departmentId);
    }

    public List<Asset> findByUserId(Long userId) {
        return assetRepository.findByUserId(userId);
    }

    public List<Asset> findByStatus(String status) {
        return assetRepository.findByStatus(status);
    }

    public Asset findByCode(String code) {
        return assetRepository.findByCode(code);
    }

    public List<Asset> search(String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) {
            return assetRepository.findAll();
        }
        return assetRepository.search(keyword.trim());
    }

    public Asset save(Asset asset) {
        // 如果没有编码，自动生成唯一编码
        if (asset.getCode() == null || asset.getCode().trim().isEmpty()) {
            asset.setCode(generateAssetCode(asset.getType()));
        }
        return assetRepository.save(asset);
    }

    /**
     * 生成唯一资产编码
     * 格式: TYPE-YYYYMMDD-XXXX (类型-日期-4位序号)
     */
    public String generateAssetCode(String assetType) {
        String typePrefix = getTypePrefix(assetType);
        String dateStr = java.time.LocalDate.now().format(java.time.format.DateTimeFormatter.ofPattern("yyyyMMdd"));
        
        // 获取当前最大ID并生成序号
        Long maxId = assetRepository.findMaxId();
        int sequence = (maxId != null ? maxId.intValue() + 1 : 1);
        String sequenceStr = String.format("%04d", sequence);
        
        return typePrefix + "-" + dateStr + "-" + sequenceStr;
    }

    /**
     * 获取资产类型前缀
     */
    private String getTypePrefix(String assetType) {
        if (assetType == null) return "OTH";
        switch (assetType) {
            case "电子设备": return "ELE";
            case "办公家具": return "FUR";
            case "车辆": return "VEH";
            default: return "OTH";
        }
    }

    @Transactional
    public void delete(Long id) {
        // 先解除与资产申请的关联
        List<AssetRequest> requests = assetRequestRepository.findByAssetId(id);
        for (AssetRequest request : requests) {
            request.setAsset(null);
            assetRequestRepository.save(request);
        }
        // 然后删除资产
        assetRepository.deleteById(id);
    }
}
