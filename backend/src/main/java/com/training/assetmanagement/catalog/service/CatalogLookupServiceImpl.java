package com.training.assetmanagement.catalog.service;

import com.training.assetmanagement.catalog.domain.*;
import com.training.assetmanagement.catalog.repository.AssetTypeRepository;
import com.training.assetmanagement.catalog.repository.AttributeDefinitionRepository;
import com.training.assetmanagement.catalog.repository.SupplierRepository;
import com.training.assetmanagement.shared.web.BusinessException;
import com.training.assetmanagement.shared.web.ErrorCode;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class CatalogLookupServiceImpl implements CatalogLookupService {

    private final AssetTypeRepository assetTypeRepository;
    private final AttributeDefinitionRepository attributeDefinitionRepository;
    private final SupplierRepository supplierRepository;

    // Khóa đọc va với khóa ghi của đổi phương thức / đổi kiểu / bỏ lựa chọn
    @Override
    @Transactional(propagation = Propagation.MANDATORY)
    public CatalogTypeSnapshot requireTypeForCreate(UUID typeId, TrackingMode trackingMode) {
        AssetType type = lockTypeForShare(typeId);
        if (!type.isActive()) {
            throw new BusinessException(ErrorCode.ASSET_TYPE_INACTIVE);
        }
        if (type.getTrackingMode() != trackingMode) {
            throw new BusinessException(ErrorCode.ASSET_TYPE_TRACKING_MODE_MISMATCH);
        }
        return snapshot(type);
    }

    @Override
    @Transactional(propagation = Propagation.MANDATORY)
    public CatalogTypeSnapshot loadTypeForEdit(UUID typeId) {
        return snapshot(lockTypeForShare(typeId));
    }

    @Override
    @Transactional(readOnly = true)
    public Supplier requireSelectableSupplier(UUID supplierId) {
        Supplier supplier = supplierRepository.findById(supplierId)
            .orElseThrow(() -> new BusinessException(ErrorCode.RESOURCE_NOT_FOUND));
        if (!supplier.isActive()) {
            throw new BusinessException(ErrorCode.SUPPLIER_INACTIVE);
        }
        return supplier;
    }

    @Override
    @Transactional(readOnly = true)
    public List<AttributeSpec> definitionsOf(UUID typeId) {
        return specsOf(typeId);
    }

    private AssetType lockTypeForShare(UUID typeId) {
        return assetTypeRepository.findByIdForShare(typeId)
            .orElseThrow(() -> new BusinessException(ErrorCode.RESOURCE_NOT_FOUND));
    }

    // Nạp định nghĩa SAU khóa
    private CatalogTypeSnapshot snapshot(AssetType type) {
        return new CatalogTypeSnapshot(type.getId(), type.getCode(), type.getTrackingMode(), specsOf(type.getId()));
    }

    private List<AttributeSpec> specsOf(UUID typeId) {
        return attributeDefinitionRepository.findByAssetTypeIdOrderByDisplayOrderAscIdAsc(typeId).stream()
            .map(AttributeDefinition::toSpec)
            .toList();
    }
}
