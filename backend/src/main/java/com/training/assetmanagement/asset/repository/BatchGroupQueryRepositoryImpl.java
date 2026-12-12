package com.training.assetmanagement.asset.repository;

import com.training.assetmanagement.asset.domain.AssetBatch;
import com.training.assetmanagement.asset.domain.BatchAttribute;
import com.training.assetmanagement.asset.domain.BatchGroup;
import com.training.assetmanagement.asset.domain.BatchGroupSortField;
import jakarta.persistence.EntityManager;
import jakarta.persistence.Tuple;
import jakarta.persistence.criteria.*;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.support.PageableExecutionUtils;

import java.time.LocalDateTime;
import java.util.*;

// Ba câu: Trang nhóm -> (đếm nhóm khi cần) -> các lô của trang. Phạm vi + bộ lọc áp lên từng lô trước khi gộp
@RequiredArgsConstructor
public class BatchGroupQueryRepositoryImpl implements BatchGroupQueryRepository {

    // Cột của câu lô: Thực thể + chỉ số nhóm
    private static final int BATCH_COLUMN = 0;
    private static final int GROUP_INDEX_COLUMN = 1;
    private static final int NO_GROUP = -1;

    private final EntityManager entityManager;

    // Cột của câu gộp - thứ tự khai báo = thứ tự select
    private enum GroupColumn {
        TYPE_ID, NAME, BATCH_COUNT, QUANTITY, AVAILABLE, MAINTENANCE, RECALLED, DISPOSED, LATEST_CREATED_AT
    }

    @Override
    public Page<BatchGroup> findGroups(Specification<AssetBatch> spec, BatchGroupSortField sortField,
                                       Sort.Direction direction, Pageable pageable) {
        List<GroupRow> rows = findGroupRows(spec, sortField, direction, pageable);
        List<List<AssetBatch>> batches = findBatches(spec, rows);
        List<BatchGroup> content = new ArrayList<>(rows.size());
        for (int i = 0; i < rows.size(); i++) {
            content.add(rows.get(i).toGroup(batches.get(i)));
        }
        // Chỉ đếm khi không suy ra được từ trang hiện tại
        return PageableExecutionUtils.getPage(content, pageable, () -> countGroups(spec));
    }

    // Bước 1: GROUP BY (loại, tên) theo collation _ci của cột; tên nhóm = MIN(name)
    private List<GroupRow> findGroupRows(Specification<AssetBatch> spec, BatchGroupSortField sortField,
                                         Sort.Direction direction, Pageable pageable) {
        CriteriaBuilder cb = entityManager.getCriteriaBuilder();
        CriteriaQuery<Tuple> query = cb.createTupleQuery();
        Root<AssetBatch> root = query.from(AssetBatch.class);
        Map<GroupColumn, Expression<?>> columns = groupColumns(cb, root);
        query.multiselect(new ArrayList<Selection<?>>(columns.values()));
        query.where(predicateOf(spec, root, query, cb));
        query.groupBy(root.get(BatchAttribute.ASSET_TYPE_ID.getPath()), root.get(BatchAttribute.NAME.getPath()));
        Expression<?> sortExpression = columns.get(switch (sortField) {
            case NAME -> GroupColumn.NAME;
            case QUANTITY -> GroupColumn.QUANTITY;
            case AVAILABLE_QUANTITY -> GroupColumn.AVAILABLE;
            case LATEST_CREATED_AT -> GroupColumn.LATEST_CREATED_AT;
        });
        // Khóa phụ cố định để trang ổn định
        query.orderBy(direction.isAscending() ? cb.asc(sortExpression) : cb.desc(sortExpression),
            cb.asc(columns.get(GroupColumn.NAME)), cb.asc(columns.get(GroupColumn.TYPE_ID)));
        return entityManager.createQuery(query)
            .setFirstResult((int) pageable.getOffset())
            .setMaxResults(pageable.getPageSize())
            .getResultList().stream()
            .map(GroupRow::of)
            .toList();
    }

    // Bước 2: Số nhóm = số dòng của câu khóa nhóm cùng WHERE (vài nghìn lô - chấp nhận)
    private long countGroups(Specification<AssetBatch> spec) {
        CriteriaBuilder cb = entityManager.getCriteriaBuilder();
        CriteriaQuery<UUID> query = cb.createQuery(UUID.class);
        Root<AssetBatch> root = query.from(AssetBatch.class);
        Path<UUID> typeId = root.get(BatchAttribute.ASSET_TYPE_ID.getPath());
        query.select(typeId)
            .where(predicateOf(spec, root, query, cb))
            .groupBy(typeId, root.get(BatchAttribute.NAME.getPath()));
        return entityManager.createQuery(query).getResultList().size();
    }

    // Bước 3: Lô của các nhóm trên trang. CASE gán lô vào nhóm bằng chính collation của cột -
    // Java không mô phỏng được utf8mb4_unicode_ci
    private List<List<AssetBatch>> findBatches(Specification<AssetBatch> spec, List<GroupRow> rows) {
        List<List<AssetBatch>> result = new ArrayList<>(rows.size());
        rows.forEach(row -> result.add(new ArrayList<>()));
        if (rows.isEmpty()) {
            return result;
        }
        CriteriaBuilder cb = entityManager.getCriteriaBuilder();
        CriteriaQuery<Tuple> query = cb.createTupleQuery();
        Root<AssetBatch> root = query.from(AssetBatch.class);
        CriteriaBuilder.Case<Integer> groupIndex = cb.selectCase();
        List<Predicate> anyGroup = new ArrayList<>(rows.size());
        for (int i = 0; i < rows.size(); i++) {
            groupIndex = groupIndex.when(rows.get(i).matches(cb, root), i);
            anyGroup.add(rows.get(i).matches(cb, root));
        }
        query.multiselect(root, groupIndex.otherwise(NO_GROUP));
        query.where(cb.and(predicateOf(spec, root, query, cb), cb.or(anyGroup.toArray(Predicate[]::new))));
        query.orderBy(cb.asc(root.get(BatchAttribute.CREATED_AT.getPath())),
            cb.asc(root.get(BatchAttribute.ID.getPath())));
        for (Tuple tuple : entityManager.createQuery(query).getResultList()) {
            int index = tuple.get(GROUP_INDEX_COLUMN, Integer.class);
            if (index != NO_GROUP) {
                result.get(index).add(tuple.get(BATCH_COLUMN, AssetBatch.class));
            }
        }
        return result;
    }

    private static Map<GroupColumn, Expression<?>> groupColumns(CriteriaBuilder cb, Root<AssetBatch> root) {
        Map<GroupColumn, Expression<?>> columns = new EnumMap<>(GroupColumn.class);
        columns.put(GroupColumn.TYPE_ID, root.<UUID>get(BatchAttribute.ASSET_TYPE_ID.getPath()));
        columns.put(GroupColumn.NAME, cb.least(root.<String>get(BatchAttribute.NAME.getPath())));
        columns.put(GroupColumn.BATCH_COUNT, cb.count(root));
        columns.put(GroupColumn.QUANTITY, sumOf(cb, root, BatchAttribute.QUANTITY));
        columns.put(GroupColumn.AVAILABLE, sumOf(cb, root, BatchAttribute.AVAILABLE_QUANTITY));
        columns.put(GroupColumn.MAINTENANCE, sumOf(cb, root, BatchAttribute.MAINTENANCE_QUANTITY));
        columns.put(GroupColumn.RECALLED, sumOf(cb, root, BatchAttribute.RECALLED_QUANTITY));
        columns.put(GroupColumn.DISPOSED, sumOf(cb, root, BatchAttribute.DISPOSED_QUANTITY));
        columns.put(GroupColumn.LATEST_CREATED_AT,
            cb.greatest(root.<LocalDateTime>get(BatchAttribute.CREATED_AT.getPath())));
        return columns;
    }

    private static Expression<Long> sumOf(CriteriaBuilder cb, Root<AssetBatch> root, BatchAttribute attribute) {
        return cb.sumAsLong(root.<Integer>get(attribute.getPath()));
    }

    private static Predicate predicateOf(Specification<AssetBatch> spec, Root<AssetBatch> root,
                                         CriteriaQuery<?> query, CriteriaBuilder cb) {
        Predicate predicate = spec.toPredicate(root, query, cb);
        return predicate == null ? cb.conjunction() : predicate;
    }

    private record GroupRow(UUID typeId, String name, long batchCount, long quantity, long available,
                            long maintenance, long recalled, long disposed, LocalDateTime latestCreatedAt) {

        static GroupRow of(Tuple tuple) {
            return new GroupRow(
                tuple.get(GroupColumn.TYPE_ID.ordinal(), UUID.class),
                tuple.get(GroupColumn.NAME.ordinal(), String.class),
                longOf(tuple, GroupColumn.BATCH_COUNT),
                longOf(tuple, GroupColumn.QUANTITY),
                longOf(tuple, GroupColumn.AVAILABLE),
                longOf(tuple, GroupColumn.MAINTENANCE),
                longOf(tuple, GroupColumn.RECALLED),
                longOf(tuple, GroupColumn.DISPOSED),
                tuple.get(GroupColumn.LATEST_CREATED_AT.ordinal(), LocalDateTime.class)
            );
        }

        // name = MIN(name) dưới collation _ci khớp mọi lô cùng nhóm
        Predicate matches(CriteriaBuilder cb, Root<AssetBatch> root) {
            return cb.and(
                cb.equal(root.get(BatchAttribute.ASSET_TYPE_ID.getPath()), typeId),
                cb.equal(root.get(BatchAttribute.NAME.getPath()), name)
            );
        }

        BatchGroup toGroup(List<AssetBatch> batches) {
            return new BatchGroup(typeId, name, batchCount, quantity, available, maintenance, recalled, disposed,
                latestCreatedAt, List.copyOf(batches));
        }

        private static long longOf(Tuple tuple, GroupColumn column) {
            Number value = tuple.get(column.ordinal(), Number.class);
            return value == null ? 0 : value.longValue();
        }
    }
}
