package com.training.assetmanagement.asset.service;

import com.training.assetmanagement.access.domain.Permission;
import com.training.assetmanagement.access.service.ActorScope;
import com.training.assetmanagement.access.service.ScopeQueryBuilder;
import com.training.assetmanagement.asset.domain.*;
import com.training.assetmanagement.asset.repository.AssetRepository;
import com.training.assetmanagement.asset.repository.AssetSpecifications;
import com.training.assetmanagement.catalog.service.CatalogLookupService;
import com.training.assetmanagement.shared.web.BusinessException;
import com.training.assetmanagement.shared.web.ErrorCode;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

// Phạm vi nằm trong cùng câu truy vấn
@Service
@RequiredArgsConstructor
public class AssetQueryServiceImpl implements AssetQueryService {

    // Vừa nhập nằm trên
    private static final Sort DEFAULT_SORT = Sort.by(Sort.Direction.DESC, AssetAttribute.CREATED_AT.getPath());
    // UUIDv7 tăng theo thời gian - trang ổn định khi trùng khóa sắp
    private static final Sort TIE_BREAKER = Sort.by(Sort.Direction.DESC, AssetAttribute.ID.getPath());

    private final AssetRepository assetRepository;
    private final ScopeQueryBuilder scopeQueryBuilder;
    private final AssetScopeBinding assetScopeBinding;
    private final CatalogLookupService catalogLookupService;
    private final AssetMovementLog assetMovementLog;
    private final AssetViewAssembler assembler;

    @Override
    @Transactional(readOnly = true)
    public Page<AssetView> list(AssetFilter filter, Pageable pageable) {
        ActorScope scope = scopeQueryBuilder.forCurrentActor();
        List<AttributeFilterTerm> terms = resolveTerms(filter.assetTypeId(), filter.attributes());
        Specification<Asset> spec = scope.viewSpec(Permission.ASSET_VIEW, assetScopeBinding)
            .and(AssetSpecifications.matching(filter, scope.getTree(), terms));
        return assembler.assetPage(assetRepository.findAll(spec, withSafeSort(pageable)), scope.getTree());
    }

    @Override
    @Transactional(readOnly = true)
    public AssetView get(UUID id) {
        ActorScope scope = scopeQueryBuilder.forCurrentActor();
        Specification<Asset> spec = scope.viewSpec(Permission.ASSET_VIEW, assetScopeBinding)
            .and(AssetSpecifications.hasId(id));
        Asset asset = assetRepository.findOne(spec)
            .orElseThrow(() -> new BusinessException(ErrorCode.RESOURCE_NOT_FOUND));
        return assembler.assetDetail(asset, scope, assetMovementLog.hasMovementsBeyondBirth(AssetKind.ASSET, id));
    }

    // attr bắt buộc kèm assetTypeId
    private List<AttributeFilterTerm> resolveTerms(UUID assetTypeId, List<AttributeCriterion> criteria) {
        if (criteria.isEmpty()) {
            return List.of();
        }
        if (assetTypeId == null) {
            throw new BusinessException(ErrorCode.VALIDATION_FAILED, "Attribute filter requires assetTypeId");
        }
        return AttributeFilterTerm.resolve(criteria, catalogLookupService.definitionsOf(assetTypeId));
    }

    // sort chỉ nhận code / name / serialNumber / warrantyExpiryDate / createdAt - khác -> 400
    private static Pageable withSafeSort(Pageable pageable) {
        Sort sort = pageable.getSort().isSorted() ? pageable.getSort() : DEFAULT_SORT;
        for (Sort.Order order : sort) {
            if (AssetAttribute.sortableByPath(order.getProperty()).isEmpty()) {
                throw new BusinessException(ErrorCode.VALIDATION_FAILED, "Unsupported sort " + order.getProperty());
            }
        }
        return PageRequest.of(pageable.getPageNumber(), pageable.getPageSize(), sort.and(TIE_BREAKER));
    }
}
