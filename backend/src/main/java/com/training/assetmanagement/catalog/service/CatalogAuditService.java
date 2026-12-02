package com.training.assetmanagement.catalog.service;

import com.training.assetmanagement.audit.domain.AuditAction;
import com.training.assetmanagement.audit.domain.AuditChanges;
import com.training.assetmanagement.catalog.domain.AssetType;
import com.training.assetmanagement.catalog.domain.Supplier;

// Mọi thay đổi định nghĩa thuộc tính ghi dưới ASSET_TYPE, action UPDATE
public interface CatalogAuditService {

    void logAssetType(AuditAction action, AssetType type, AuditChanges changes);

    void logSupplier(AuditAction action, Supplier supplier, AuditChanges changes);
}
