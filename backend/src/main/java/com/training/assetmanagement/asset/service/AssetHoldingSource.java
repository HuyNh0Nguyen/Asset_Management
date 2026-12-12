package com.training.assetmanagement.asset.service;

import com.training.assetmanagement.asset.domain.AssetKind;
import com.training.assetmanagement.asset.domain.HolderRef;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Path;
import jakarta.persistence.criteria.Predicate;

import java.util.Set;
import java.util.UUID;

// Cổng vào allocations (bảng của lifecycle) cho phạm vi xem - vị từ nằm TRONG câu truy vấn
public interface AssetHoldingSource {

    // EXISTS cấp phát OPEN có người giữ thuộc các đơn vị này
    Predicate heldInUnits(AssetKind kind, Path<UUID> targetId, CriteriaQuery<?> query, CriteriaBuilder cb,
                          Set<UUID> unitIds);

    // EXISTS cấp phát OPEN do chính người này giữ
    Predicate heldBy(AssetKind kind, Path<UUID> targetId, CriteriaQuery<?> query, CriteriaBuilder cb, UUID userId);

    // Đường ghi: Dựng ScopeTarget sau khi khóa dòng chủ
    Set<HolderRef> openHolders(AssetKind kind, UUID targetId);
}
