package com.training.assetmanagement.asset.service;

import com.training.assetmanagement.access.domain.ActorContext;
import com.training.assetmanagement.access.service.CurrentActor;
import com.training.assetmanagement.asset.domain.AssetKind;
import com.training.assetmanagement.audit.domain.*;
import com.training.assetmanagement.audit.service.AuditLogger;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

// Khuôn CatalogAuditService
@Service
@RequiredArgsConstructor
public class AssetAuditServiceImpl implements AssetAuditService {

    private final AuditLogger auditLogger;
    private final CurrentActor currentActor;

    @Override
    @Transactional(propagation = Propagation.MANDATORY)
    public void log(AuditAction action, AssetKind kind, UUID targetId, String targetCode, AuditChanges changes) {
        ActorContext actor = currentActor.get();
        auditLogger.log(new AuditActor(actor.userId(), actor.roleCodes()),
            new AuditEvent(action, targetTypeOf(kind), targetId, targetCode, changes.oldValue(), changes.newValue()));
    }

    private static AuditTargetType targetTypeOf(AssetKind kind) {
        return kind == AssetKind.ASSET ? AuditTargetType.ASSET : AuditTargetType.ASSET_BATCH;
    }
}
