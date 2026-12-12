package com.training.assetmanagement.asset.service;

import com.training.assetmanagement.access.domain.ScopeTarget;
import com.training.assetmanagement.access.service.ScopeBinding;
import com.training.assetmanagement.asset.domain.AssetBatch;
import com.training.assetmanagement.asset.domain.AssetKind;
import com.training.assetmanagement.asset.domain.BatchAttribute;
import com.training.assetmanagement.asset.domain.HolderRef;
import jakarta.persistence.criteria.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Optional;
import java.util.Set;
import java.util.UUID;

// Cùng khuôn AssetScopeBinding, nối qua batch_id
@Component
@RequiredArgsConstructor
public class BatchScopeBinding implements ScopeBinding<AssetBatch> {

    private final AssetHoldingSource assetHoldingSource;

    @Override
    public Expression<UUID> managingUnit(Root<AssetBatch> root, CriteriaQuery<?> query, CriteriaBuilder cb) {
        return root.get(BatchAttribute.MANAGING_UNIT_ID.getPath());
    }

    @Override
    public Optional<Predicate> usingUnitIn(Root<AssetBatch> root, CriteriaQuery<?> query, CriteriaBuilder cb,
                                           Set<UUID> unitIds) {
        return Optional.of(assetHoldingSource.heldInUnits(AssetKind.BATCH, idOf(root), query, cb, unitIds));
    }

    @Override
    public Optional<Predicate> self(Root<AssetBatch> root, CriteriaQuery<?> query, CriteriaBuilder cb, UUID userId) {
        return Optional.of(assetHoldingSource.heldBy(AssetKind.BATCH, idOf(root), query, cb, userId));
    }

    @Override
    public boolean selfAppliesToAct() {
        return false;
    }

    public ScopeTarget target(AssetBatch batch) {
        Set<HolderRef> holders = assetHoldingSource.openHolders(AssetKind.BATCH, batch.getId());
        return new ScopeTarget(batch.getManagingUnitId(), HolderRef.unitIds(holders), HolderRef.userIds(holders),
            selfAppliesToAct());
    }

    private static Path<UUID> idOf(Root<AssetBatch> root) {
        return root.get(BatchAttribute.ID.getPath());
    }
}
