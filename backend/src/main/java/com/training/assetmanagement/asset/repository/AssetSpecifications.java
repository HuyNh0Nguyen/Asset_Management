package com.training.assetmanagement.asset.repository;

import com.training.assetmanagement.asset.domain.Asset;
import com.training.assetmanagement.asset.domain.AssetAttribute;
import com.training.assetmanagement.asset.domain.AssetFilter;
import com.training.assetmanagement.asset.domain.AttributeFilterTerm;
import com.training.assetmanagement.organization.domain.OrgTree;
import com.training.assetmanagement.shared.persistence.LikePatterns;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.Path;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.UUID;

// Bộ lọc danh sách tài sản cá biệt - kết hợp AND với viewSpec(ASSET_VIEW)
public final class AssetSpecifications {

    public static Specification<Asset> hasId(UUID id) {
        return (root, query, cb) -> cb.equal(root.get(AssetAttribute.ID.getPath()), id);
    }

    public static Specification<Asset> matching(AssetFilter filter, OrgTree tree, List<AttributeFilterTerm> terms) {
        return (root, query, cb) -> {
            List<Predicate> all = new ArrayList<>();
            if (filter.q() != null && !filter.q().isBlank()) {
                // Collation _ci: Không phân biệt hoa thường, dấu
                String pattern = LikePatterns.contains(filter.q());
                all.add(cb.or(
                    cb.like(root.get(AssetAttribute.CODE.getPath()), pattern, LikePatterns.ESCAPE),
                    cb.like(root.get(AssetAttribute.NAME.getPath()), pattern, LikePatterns.ESCAPE),
                    cb.like(root.get(AssetAttribute.SERIAL_NUMBER.getPath()), pattern, LikePatterns.ESCAPE)
                ));
            }
            if (filter.assetTypeId() != null) {
                all.add(cb.equal(root.get(AssetAttribute.ASSET_TYPE_ID.getPath()), filter.assetTypeId()));
            }
            if (filter.status() != null) {
                all.add(cb.equal(root.get(AssetAttribute.STATUS.getPath()), filter.status()));
            }
            if (filter.managingUnitId() != null) {
                // Cả cây con: Lọc chi nhánh ra cả phòng ban bên dưới
                all.add(in(cb, root.get(AssetAttribute.MANAGING_UNIT_ID.getPath()),
                    tree.subtreeIds(filter.managingUnitId())));
            }
            if (filter.supplierId() != null) {
                all.add(cb.equal(root.get(AssetAttribute.SUPPLIER_ID.getPath()), filter.supplierId()));
            }
            Path<LocalDate> warranty = root.get(AssetAttribute.WARRANTY_EXPIRY_DATE.getPath());
            if (filter.warrantyFrom() != null) {
                all.add(cb.greaterThanOrEqualTo(warranty, filter.warrantyFrom()));
            }
            if (filter.warrantyTo() != null) {
                all.add(cb.lessThanOrEqualTo(warranty, filter.warrantyTo()));
            }
            Path<String> attributesJson = root.get(AssetAttribute.ATTRIBUTES_RAW.getPath());
            terms.forEach(term -> all.add(AttributePredicates.of(cb, attributesJson, term)));
            return cb.and(all.toArray(Predicate[]::new));
        };
    }

    // Tách khỏi matching: service AND riêng sau khi FinanceFieldGuard đã cho qua
    // true = đã ghi nhận nguyên giá, false = chưa (IS NULL)
    public static Specification<Asset> financeRecorded(boolean recorded) {
        return (root, query, cb) -> {
            Path<Long> cost = root.get(AssetAttribute.ORIGINAL_COST.getPath());
            return recorded ? cb.isNotNull(cost) : cb.isNull(cost);
        };
    }

    // Tập rỗng -> không dòng nào; không bao giờ sinh IN ()
    private static Predicate in(CriteriaBuilder cb, Path<UUID> path, Collection<UUID> values) {
        return values.isEmpty() ? cb.disjunction() : path.in(values);
    }

    private AssetSpecifications() {}
}
