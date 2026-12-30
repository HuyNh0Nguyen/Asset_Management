package com.training.assetmanagement.asset.repository;

import com.training.assetmanagement.asset.domain.*;
import com.training.assetmanagement.organization.domain.OrgTree;
import com.training.assetmanagement.shared.persistence.LikePatterns;
import jakarta.persistence.criteria.*;
import org.springframework.data.jpa.domain.Specification;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.UUID;

// Bộ lọc lô - áp lên từng lô TRƯỚC khi gộp nhóm
public final class BatchSpecifications {

    public static Specification<AssetBatch> hasId(UUID id) {
        return (root, query, cb) -> cb.equal(root.get(BatchAttribute.ID.getPath()), id);
    }

    public static Specification<AssetBatch> matching(BatchFilter filter, OrgTree tree, List<AttributeFilterTerm> terms) {
        return (root, query, cb) -> {
            List<Predicate> all = new ArrayList<>();
            if (filter.q() != null && !filter.q().isBlank()) {
                String pattern = LikePatterns.contains(filter.q());
                all.add(cb.or(
                    cb.like(root.get(BatchAttribute.CODE.getPath()), pattern, LikePatterns.ESCAPE),
                    cb.like(root.get(BatchAttribute.NAME.getPath()), pattern, LikePatterns.ESCAPE)
                ));
            }
            if (filter.assetTypeId() != null) {
                all.add(cb.equal(root.get(BatchAttribute.ASSET_TYPE_ID.getPath()), filter.assetTypeId()));
            }
            if (filter.managingUnitId() != null) {
                all.add(in(cb, root.get(BatchAttribute.MANAGING_UNIT_ID.getPath()),
                    tree.subtreeIds(filter.managingUnitId())));
            }
            if (filter.supplierId() != null) {
                all.add(cb.equal(root.get(BatchAttribute.SUPPLIER_ID.getPath()), filter.supplierId()));
            }
            if (filter.status() != null) {
                all.add(hasStatus(cb, root, filter.status()));
            }
            Path<String> attributesJson = root.get(BatchAttribute.ATTRIBUTES_RAW.getPath());
            terms.forEach(term -> all.add(AttributePredicates.of(cb, attributesJson, term)));
            return cb.and(all.toArray(Predicate[]::new));
        };
    }

    // Tách khỏi matching: service AND riêng sau khi FinanceFieldGuuard đã cho qua
    public static Specification<AssetBatch> financeRecorded(boolean recorded) {
        return (root, query, cb) -> {
            Path<Long> cost = root.get(BatchAttribute.UNIT_COST.getPath());
            return recorded ? cb.isNotNull(cost) : cb.isNull(cost);
        };
    }

    // Trạng thái của lô = bộ đếm tương ứng > 0; ALLOCATED = phần suy ra > 0
    private static Predicate hasStatus(CriteriaBuilder cb, Root<AssetBatch> root, AssetStatus status) {
        Expression<Integer> available = root.get(BatchAttribute.AVAILABLE_QUANTITY.getPath());
        Expression<Integer> maintenance = root.get(BatchAttribute.MAINTENANCE_QUANTITY.getPath());
        Expression<Integer> recalled = root.get(BatchAttribute.RECALLED_QUANTITY.getPath());
        Expression<Integer> disposed = root.get(BatchAttribute.DISPOSED_QUANTITY.getPath());
        return switch (status) {
            case AVAILABLE -> cb.gt(available, 0);
            case IN_MAINTENANCE -> cb.gt(maintenance, 0);
            case RECALLED -> cb.gt(recalled, 0);
            case DISPOSED -> cb.gt(disposed, 0);
            case ALLOCATED -> cb.gt(cb.diff(root.<Integer>get(BatchAttribute.QUANTITY.getPath()),
                cb.sum(cb.sum(available, maintenance), cb.sum(recalled, disposed))), 0);
        };
    }

    private static Predicate in(CriteriaBuilder cb, Path<UUID> path, Collection<UUID> values) {
        return values.isEmpty() ? cb.disjunction() : path.in(values);
    }

    private BatchSpecifications() {}
}
