package com.training.assetmanagement.catalog.service;

import com.training.assetmanagement.catalog.domain.*;
import com.training.assetmanagement.catalog.repository.SupplierRepository;
import com.training.assetmanagement.catalog.repository.SupplierSpecifications;
import com.training.assetmanagement.shared.web.BusinessException;
import com.training.assetmanagement.shared.web.ErrorCode;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.UUID;

// list / get chỉ cho CATALOG_MANAGE (controller chặn) nên allowedActions tính với canManage = true
@Service
@RequiredArgsConstructor
public class SupplierQueryServiceImpl implements SupplierQueryService {

    private static final Sort DEFAULT_SORT = Sort.by(SupplierAttribute.NAME.getPath());

    private final SupplierRepository supplierRepository;
    private final CatalogUsageSource catalogUsageSource;

    // usage theo trang: Một lần usageBySupplier cho id của trang
    @Override
    @Transactional(readOnly = true)
    public Page<SupplierView> list(SupplierFilter filter, Pageable pageable) {
        Page<Supplier> page = supplierRepository.findAll(SupplierSpecifications.matching(filter), withSafeSort(pageable));
        Map<UUID, CatalogUsage> usages = catalogUsageSource.usageBySupplier(
            page.getContent().stream().map(Supplier::getId).toList()
        );
        return page.map(supplier -> toView(supplier, usages.getOrDefault(supplier.getId(), CatalogUsage.EMPTY)));
    }

    @Override
    @Transactional(readOnly = true)
    public SupplierView get(UUID id) {
        Supplier supplier = supplierRepository.findById(id)
            .orElseThrow(() -> new BusinessException(ErrorCode.RESOURCE_NOT_FOUND));
        CatalogUsage usage = catalogUsageSource.usageBySupplier(List.of(id)).getOrDefault(id, CatalogUsage.EMPTY);
        return toView(supplier, usage);
    }

    @Override
    @Transactional(readOnly = true)
    public List<SupplierOption> listOptions() {
        return supplierRepository.findAllOptions();
    }

    private static SupplierView toView(Supplier supplier, CatalogUsage usage) {
        return new SupplierView(supplier, usage, SupplierRules.allowedActions(supplier, usage, true));
    }

    // sort chỉ nhận code / name / createdAt - trường khác -> 400
    private static Pageable withSafeSort(Pageable pageable) {
        Sort sort = pageable.getSort().isSorted() ? pageable.getSort() : DEFAULT_SORT;
        for (Sort.Order order : sort) {
            if (SupplierAttribute.sortableByPath(order.getProperty()).isEmpty()) {
                throw new BusinessException(ErrorCode.VALIDATION_FAILED, "Unsupported sort " + order.getProperty());
            }
        }
        return PageRequest.of(pageable.getPageNumber(), pageable.getPageSize(), sort);
    }
}
