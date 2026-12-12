package com.training.assetmanagement.lifecycle.service;

import com.training.assetmanagement.asset.domain.AssetKind;
import com.training.assetmanagement.asset.domain.HolderRef;
import com.training.assetmanagement.asset.service.AssetHoldingSource;
import com.training.assetmanagement.lifecycle.domain.AllocationHolding;
import com.training.assetmanagement.lifecycle.domain.AllocationStatus;
import com.training.assetmanagement.lifecycle.domain.HoldingAttribute;
import com.training.assetmanagement.lifecycle.repository.AllocationHoldingRepository;
import jakarta.persistence.criteria.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

// Vị từ EXISTS trên cấp phát OPEN - nằm trong câu truy vấn của asset, không tính trước danh sách id
@Service
@RequiredArgsConstructor
public class LifecycleAssetHoldingSource implements AssetHoldingSource {

    private final AllocationHoldingRepository allocationHoldingRepository;

    @Override
    public Predicate heldInUnits(AssetKind kind, Path<UUID> targetId, CriteriaQuery<?> query, CriteriaBuilder cb,
                                 Set<UUID> unitIds) {
        if (unitIds.isEmpty()) {
            return cb.disjunction();
        }
        return existsOpen(kind, targetId, query, cb,
            holding -> holding.get(HoldingAttribute.HOLDER_UNIT_ID.getPath()).in(unitIds));
    }

    @Override
    public Predicate heldBy(AssetKind kind, Path<UUID> targetId, CriteriaQuery<?> query, CriteriaBuilder cb,
                            UUID userId) {
        return existsOpen(kind, targetId, query, cb,
            holding -> cb.equal(holding.get(HoldingAttribute.HOLDER_ID.getPath()), userId));
    }

    @Override
    @Transactional(readOnly = true)
    public Set<HolderRef> openHolders(AssetKind kind, UUID targetId) {
        List<AllocationHolding> holdings = kind == AssetKind.ASSET
            ? allocationHoldingRepository.findByAssetIdAndStatus(targetId, AllocationStatus.OPEN)
            : allocationHoldingRepository.findByBatchIdAndStatus(targetId, AllocationStatus.OPEN);
        return holdings.stream()
            .map(holding -> new HolderRef(holding.getHolderId(), holding.getHolderUnitId()))
            .collect(Collectors.toUnmodifiableSet());
    }

    private static Predicate existsOpen(AssetKind kind, Path<UUID> targetId, CriteriaQuery<?> query,
                                        CriteriaBuilder cb, Function<Root<AllocationHolding>, Predicate> condition) {
        Subquery<Integer> subquery = query.subquery(Integer.class);
        Root<AllocationHolding> holding = subquery.from(AllocationHolding.class);
        subquery.select(cb.literal(1)).where(
            cb.equal(holding.get(HoldingAttribute.targetOf(kind).getPath()), targetId),
            cb.equal(holding.get(HoldingAttribute.STATUS.getPath()), AllocationStatus.OPEN),
            condition.apply(holding)
        );
        return cb.exists(subquery);
    }
}
