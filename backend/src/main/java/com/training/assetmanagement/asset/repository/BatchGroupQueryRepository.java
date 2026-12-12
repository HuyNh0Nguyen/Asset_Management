package com.training.assetmanagement.asset.repository;

import com.training.assetmanagement.asset.domain.AssetBatch;
import com.training.assetmanagement.asset.domain.BatchGroup;
import com.training.assetmanagement.asset.domain.BatchGroupSortField;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;

// Phân trang THEO NHÓM (loại, tên) - findAll(spec, pageable) không gộp được
public interface BatchGroupQueryRepository {

    Page<BatchGroup> findGroups(Specification<AssetBatch> spec, BatchGroupSortField sortField,
                                Sort.Direction direction, Pageable pageable);
}
