package com.training.assetmanagement.asset.service;

import com.training.assetmanagement.asset.domain.AssetKind;
import com.training.assetmanagement.audit.domain.AuditAction;
import com.training.assetmanagement.audit.domain.AuditChanges;

import java.util.UUID;

public interface AssetAuditService {

    // Cùng giao dịch nghiệp vụ - rollback thì Audit rollback theo
    void log(AuditAction action, AssetKind kind, UUID targetId, String targetCode, AuditChanges changes);
}
