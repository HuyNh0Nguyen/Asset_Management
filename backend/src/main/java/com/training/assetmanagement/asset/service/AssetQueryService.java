package com.training.assetmanagement.asset.service;

import com.training.assetmanagement.asset.domain.AssetFilter;
import com.training.assetmanagement.asset.domain.AssetView;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.UUID;

public interface AssetQueryService {

    Page<AssetView> list(AssetFilter filter, Pageable pageable);

    // Ngoài phạm vi xem -> 404 như id không tồn tại
    AssetView get(UUID id);
}
