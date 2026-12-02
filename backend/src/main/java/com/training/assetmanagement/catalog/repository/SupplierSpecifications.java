package com.training.assetmanagement.catalog.repository;

import com.training.assetmanagement.catalog.domain.Supplier;
import com.training.assetmanagement.catalog.domain.SupplierAttribute;
import com.training.assetmanagement.catalog.domain.SupplierFilter;
import com.training.assetmanagement.shared.persistence.LikePatterns;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;

import java.util.ArrayList;
import java.util.List;

// Bộ lọc danh sách nhà cung cấp
public final class SupplierSpecifications {

    public static Specification<Supplier> matching(SupplierFilter filter) {
        return (root, query, cb) -> {
            List<Predicate> all = new ArrayList<>();
            if (filter.q() != null && !filter.q().isBlank()) {
                // Collation _ci: Không phân biệt hoa thường, dấu
                String pattern = LikePatterns.contains(filter.q());
                all.add(cb.or(
                    cb.like(root.get(SupplierAttribute.CODE.getPath()), pattern, LikePatterns.ESCAPE),
                    cb.like(root.get(SupplierAttribute.NAME.getPath()), pattern, LikePatterns.ESCAPE),
                    cb.like(root.get(SupplierAttribute.TAX_CODE.getPath()), pattern, LikePatterns.ESCAPE),
                    cb.like(root.get(SupplierAttribute.CONTACT_NAME.getPath()), pattern, LikePatterns.ESCAPE)
                ));
            }
            if (filter.status() != null) {
                all.add(cb.equal(root.get(SupplierAttribute.STATUS.getPath()), filter.status()));
            }
            return cb.and(all.toArray(Predicate[]::new));
        };
    }

    private SupplierSpecifications() {}
}
