package com.training.assetmanagement.asset.service;

import com.training.assetmanagement.access.domain.ScopeTarget;
import com.training.assetmanagement.access.service.ScopeBinding;
import com.training.assetmanagement.asset.domain.Asset;
import com.training.assetmanagement.asset.domain.AssetAttribute;
import com.training.assetmanagement.asset.domain.AssetKind;
import com.training.assetmanagement.asset.domain.HolderRef;
import jakarta.persistence.criteria.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Optional;
import java.util.Set;
import java.util.UUID;

// Xem = quản lý ∨ đơn vị sử dụng ∨ SELF; tác động = chỉ đơn vị quản lý
@Component
@RequiredArgsConstructor
public class AssetScopeBinding implements ScopeBinding<Asset> {

    private final AssetHoldingSource assetHoldingSource;

    @Override
    public Expression<UUID> managingUnit(Root<Asset> root, CriteriaQuery<?> query, CriteriaBuilder cb) {
        return root.get(AssetAttribute.MANAGING_UNIT_ID.getPath());
    }

    @Override
    public Optional<Predicate> usingUnitIn(Root<Asset> root, CriteriaQuery<?> query, CriteriaBuilder cb,
                                           Set<UUID> unitIds) {
        return Optional.of(assetHoldingSource.heldInUnits(AssetKind.ASSET, idOf(root), query, cb, unitIds));
    }

    @Override
    public Optional<Predicate> self(Root<Asset> root, CriteriaQuery<?> query, CriteriaBuilder cb, UUID userId) {
        return Optional.of(assetHoldingSource.heldBy(AssetKind.ASSET, idOf(root), query, cb, userId));
    }

    // Người giữ xem được, không tác động được
    @Override
    public boolean selfAppliesToAct() {
        return false;
    }

    // Đường ghi - gọi SAU khóa dòng tài sản
    public ScopeTarget target(Asset asset) {
        Set<HolderRef> holders = assetHoldingSource.openHolders(AssetKind.ASSET, asset.getId());
        return new ScopeTarget(asset.getManagingUnitId(), HolderRef.unitIds(holders), HolderRef.userIds(holders),
            selfAppliesToAct());
    }

    private static Path<UUID> idOf(Root<Asset> root) {
        return root.get(AssetAttribute.ID.getPath());
    }
}
