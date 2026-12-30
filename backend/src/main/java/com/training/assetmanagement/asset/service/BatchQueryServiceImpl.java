package com.training.assetmanagement.asset.service;

import com.training.assetmanagement.access.domain.FinanceTarget;
import com.training.assetmanagement.access.domain.Permission;
import com.training.assetmanagement.access.service.ActorScope;
import com.training.assetmanagement.access.service.FinanceAccess;
import com.training.assetmanagement.access.service.FinanceFieldGuard;
import com.training.assetmanagement.access.service.ScopeQueryBuilder;
import com.training.assetmanagement.asset.domain.*;
import com.training.assetmanagement.asset.repository.AssetBatchRepository;
import com.training.assetmanagement.asset.repository.BatchSpecifications;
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
import java.util.Set;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class BatchQueryServiceImpl implements BatchQueryService {

    private static final BatchGroupSortField DEFAULT_SORT_FIELD = BatchGroupSortField.NAME;

    private final AssetBatchRepository assetBatchRepository;
    private final ScopeQueryBuilder scopeQueryBuilder;
    private final BatchScopeBinding batchScopeBinding;
    private final CatalogLookupService catalogLookupService;
    private final AssetMovementLog assetMovementLog;
    private final AssetViewAssembler assembler;
    private final FinanceFieldGuard financeFieldGuard;
    private final FinanceAccess financeAccess;

    // Tổng nhóm chỉ gồm lô người xem thấy - không suy ra được tồn kho đơn vị khác
    @Override
    @Transactional(readOnly = true)
    public Page<BatchGroupView> listGroups(BatchFilter filter, Pageable pageable) {
        ActorScope scope = scopeQueryBuilder.forCurrentActor();
        // Kiểm 403 trước firstSafeOrder - sort=unitCost có quyền thì ra 400 (nhóm không sắp theo [TC])
        Set<String> financeKeys = FinanceQueryKeys.of(filter.financeKeys(), pageable.getSort());
        financeFieldGuard.checkSortOrFilter(FinanceTarget.ASSET_BATCH, financeKeys, scope);

        List<AttributeFilterTerm> terms = resolveTerms(filter.assetTypeId(), filter.attributes());
        Specification<AssetBatch> spec = scope.viewSpec(Permission.ASSET_VIEW, batchScopeBinding)
            .and(BatchSpecifications.matching(filter, scope.getTree(), terms));
        // Lọc / thu hẹp từng lô TRƯỚC khi gộp: Tổng nhóm chỉ gồm lô được xem tài chính
        if (filter.financeRecorded() != null) {
            spec = spec.and(BatchSpecifications.financeRecorded(filter.financeRecorded()));
        }
        if (FinanceQueryKeys.touches(FinanceTarget.ASSET_BATCH, financeKeys)) {
            spec = spec.and(financeAccess.viewableSpec(scope, batchScopeBinding));
        }
        Sort.Order order = firstSafeOrder(pageable.getSort());
        BatchGroupSortField sortField = order == null
            ? DEFAULT_SORT_FIELD
            : BatchGroupSortField.byProperty(order.getProperty()).orElseThrow();
        Sort.Direction direction = order == null ? Sort.Direction.ASC : order.getDirection();
        return assembler.groupPage(assetBatchRepository.findGroups(spec, sortField, direction,
            PageRequest.of(pageable.getPageNumber(), pageable.getPageSize())), scope);
    }

    @Override
    @Transactional(readOnly = true)
    public BatchView get(UUID id) {
        ActorScope scope = scopeQueryBuilder.forCurrentActor();
        Specification<AssetBatch> spec = scope.viewSpec(Permission.ASSET_VIEW, batchScopeBinding)
            .and(BatchSpecifications.hasId(id));
        AssetBatch batch = assetBatchRepository.findOne(spec)
            .orElseThrow(() -> new BusinessException(ErrorCode.RESOURCE_NOT_FOUND));
        return assembler.batchDetail(batch, scope, assetMovementLog.hasMovementsBeyondBirth(AssetKind.BATCH, id));
    }

    private List<AttributeFilterTerm> resolveTerms(UUID assetTypeId, List<AttributeCriterion> criteria) {
        if (criteria.isEmpty()) {
            return List.of();
        }
        if (assetTypeId == null) {
            throw new BusinessException(ErrorCode.VALIDATION_FAILED, "Attribute filter requires assetTypeId");
        }
        return AttributeFilterTerm.resolve(criteria, catalogLookupService.definitionsOf(assetTypeId));
    }

    // sort chỉ nhận name / quantity / availableQuantity / latestCreatedAt - khác -> 400; dùng khóa đầu tiên
    private static Sort.Order firstSafeOrder(Sort sort) {
        for (Sort.Order order : sort) {
            if (BatchGroupSortField.byProperty(order.getProperty()).isEmpty()) {
                throw new BusinessException(ErrorCode.VALIDATION_FAILED, "Unsupported sort " + order.getProperty());
            }
        }
        return sort.stream().findFirst().orElse(null);
    }
}
