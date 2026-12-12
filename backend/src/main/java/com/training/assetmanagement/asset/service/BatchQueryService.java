package com.training.assetmanagement.asset.service;

import com.training.assetmanagement.asset.domain.BatchFilter;
import com.training.assetmanagement.asset.domain.BatchGroupView;
import com.training.assetmanagement.asset.domain.BatchView;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.UUID;

public interface BatchQueryService {

    // Phân trang theo nhóm (loại, tên) - mỗi nhóm nhúng sẵn các lô
    Page<BatchGroupView> listGroups(BatchFilter filter, Pageable pageable);

    BatchView get(UUID id);
}
