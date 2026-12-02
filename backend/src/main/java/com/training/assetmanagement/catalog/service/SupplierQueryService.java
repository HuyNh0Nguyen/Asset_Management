package com.training.assetmanagement.catalog.service;

import com.training.assetmanagement.catalog.domain.SupplierFilter;
import com.training.assetmanagement.catalog.domain.SupplierOption;
import com.training.assetmanagement.catalog.domain.SupplierView;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.UUID;

public interface SupplierQueryService {

    Page<SupplierView> list(SupplierFilter filter, Pageable pageable);

    SupplierView get(UUID id);

    // Trọn danh sách rút gọn cho bộ chọn - mọi người đã đăng nhập
    List<SupplierOption> listOptions();
}
