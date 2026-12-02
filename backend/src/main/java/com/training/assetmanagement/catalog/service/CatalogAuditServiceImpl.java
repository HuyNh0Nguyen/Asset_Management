package com.training.assetmanagement.catalog.service;

import com.training.assetmanagement.access.domain.ActorContext;
import com.training.assetmanagement.access.service.CurrentActor;
import com.training.assetmanagement.audit.domain.*;
import com.training.assetmanagement.audit.service.AuditLogger;
import com.training.assetmanagement.catalog.domain.AssetType;
import com.training.assetmanagement.catalog.domain.Supplier;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.UUID;

// Khuôn UserAuditServiceImpl: target_code = mã loại / mã nhà cung cấp; actor_roles = vai trò lúc bắt đầu request.
// AuditLogger tự bắt buộc MANDATORY - lỗi giữa chừng thì Audit rollback cùng nghiệp vụ
@Service
@RequiredArgsConstructor
public class CatalogAuditServiceImpl implements CatalogAuditService {

    private final CurrentActor currentActor;
    private final AuditLogger auditLogger;

    @Override
    public void logAssetType(AuditAction action, AssetType type, AuditChanges changes) {
        log(action, AuditTargetType.ASSET_TYPE, type.getId(), type.getCode(), changes);
    }

    @Override
    public void logSupplier(AuditAction action, Supplier supplier, AuditChanges changes) {
        log(action, AuditTargetType.SUPPLIER, supplier.getId(), supplier.getCode(), changes);
    }

    private void log(AuditAction action, AuditTargetType targetType, UUID targetId, String targetCode,
                     AuditChanges changes) {
        ActorContext actor = currentActor.get();
        auditLogger.log(new AuditActor(actor.userId(), actor.roleCodes()),
            new AuditEvent(action, targetType, targetId, targetCode, changes.oldValue(), changes.newValue()));
    }
}
