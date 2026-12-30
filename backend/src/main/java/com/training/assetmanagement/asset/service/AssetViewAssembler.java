package com.training.assetmanagement.asset.service;

import com.training.assetmanagement.access.domain.FinanceTarget;
import com.training.assetmanagement.access.domain.Permission;
import com.training.assetmanagement.access.service.ActorScope;
import com.training.assetmanagement.access.service.FinanceAccess;
import com.training.assetmanagement.asset.domain.*;
import com.training.assetmanagement.asset.repository.AssetBatchRepository;
import com.training.assetmanagement.catalog.domain.AssetTypeRef;
import com.training.assetmanagement.catalog.domain.SupplierRef;
import com.training.assetmanagement.catalog.service.CatalogLookupService;
import com.training.assetmanagement.organization.domain.OrgTree;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Component;

import java.time.Clock;
import java.time.LocalDate;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

// Ghép tài sản / lô với tên loại, nhà cung cấp, đơn vị - một truy vấn mỗi loại tham chiếu cho cả trang
// Nơi DUY NHẤT gắn finance: controller, mapper không tự quyết định
@Component
@RequiredArgsConstructor
public class AssetViewAssembler {

    private final CatalogLookupService catalogLookupService;
    private final AssetBatchRepository assetBatchRepository;
    private final FinanceAccess financeAccess;
    private final AssetDisposalDateSource disposalDateSource;
    private final Clock clock;

    // Danh sách không tính allowedActions (mỗi dòng sẽ thêm một truy vấn biến động)
    public Page<AssetView> assetPage(Page<Asset> page, ActorScope scope) {
        List<Asset> assets = page.getContent();
        Map<UUID, AssetTypeRef> types = catalogLookupService.typeRefs(idsOf(assets, Asset::getAssetTypeId));
        Map<UUID, SupplierRef> suppliers = catalogLookupService.supplierRefs(idsOf(assets, Asset::getSupplierId));
        Map<UUID, AssetFinanceView> finances = assetFinances(assets, scope);
        return page.map(asset -> assetView(asset, types, suppliers, scope.getTree(), List.of(),
            finances.get(asset.getId())));
    }

    public AssetView assetDetail(Asset asset, ActorScope scope, boolean hasMovementsBeyondBirth) {
        Map<UUID, AssetTypeRef> types = catalogLookupService.typeRefs(Set.of(asset.getAssetTypeId()));
        Map<UUID, SupplierRef> suppliers = catalogLookupService.supplierRefs(Set.of(asset.getSupplierId()));
        AssetFacts facts = factsOf(scope, FinanceTarget.ASSET, asset.getManagingUnitId(), asset.isReadOnly(),
            hasMovementsBeyondBirth);
        return assetView(asset, types, suppliers, scope.getTree(), AssetRules.allowedActions(facts),
            assetFinances(List.of(asset), scope).get(asset.getId()));
    }

    public BatchView batchDetail(AssetBatch batch, ActorScope scope, boolean hasMovementsBeyondBirth) {
        Map<UUID, AssetTypeRef> types = catalogLookupService.typeRefs(Set.of(batch.getAssetTypeId()));
        Map<UUID, SupplierRef> suppliers = catalogLookupService.supplierRefs(Set.of(batch.getSupplierId()));
        AssetFacts facts = factsOf(scope, FinanceTarget.ASSET_BATCH, batch.getManagingUnitId(), batch.isReadOnly(),
            hasMovementsBeyondBirth);
        BatchRef splitFrom = batch.getSplitFromBatchId() == null ? null : new BatchRef(batch.getSplitFromBatchId(),
            assetBatchRepository.findCodeById(batch.getSplitFromBatchId()).orElse(null));
        return batchView(batch, types, suppliers, scope.getTree(), splitFrom, BatchRules.allowedActions(facts),
            batchFinance(batch, scope, today()));
    }

    // Dòng nhóm KHÔNG mang finance - từng lô lọc theo đơn vị quản lý của chính lô
    public Page<BatchGroupView> groupPage(Page<BatchGroup> page, ActorScope scope) {
        List<BatchGroup> groups = page.getContent();
        List<AssetBatch> batches = groups.stream().flatMap(group -> group.batches().stream()).toList();
        Map<UUID, AssetTypeRef> types = catalogLookupService.typeRefs(idsOf(groups, BatchGroup::assetTypeId));
        Map<UUID, SupplierRef> suppliers = catalogLookupService.supplierRefs(idsOf(batches, AssetBatch::getSupplierId));
        LocalDate today = today();
        return page.map(group -> new BatchGroupView(group, typeOf(types, group.assetTypeId()), group.batches().stream()
            .map(batch -> batchView(batch, types, suppliers, scope.getTree(), null, List.of(),
                batchFinance(batch, scope, today)))
            .toList()));
    }

    // Thêm tối đa MỘT truy vấn mỗi trang (ngày thanh lý) - bỏ qua khi không có dòng DISPOSED được xem
    private Map<UUID, AssetFinanceView> assetFinances(List<Asset> assets, ActorScope scope) {
        List<Asset> visible = assets.stream()
            .filter(asset -> canViewFinance(scope, FinanceTarget.ASSET, asset.getManagingUnitId()))
            .toList();
        if (visible.isEmpty()) {
            return Map.of();
        }
        Set<UUID> disposedIds = visible.stream()
            .filter(asset -> asset.getStatus() == AssetStatus.DISPOSED)
            .map(Asset::getId)
            .collect(Collectors.toSet());
        Map<UUID, LocalDate> disposalDates = disposedIds.isEmpty()
            ? Map.of()
            : disposalDateSource.disposalDates(disposedIds);
        LocalDate today = today();
        return visible.stream().collect(Collectors.toMap(Asset::getId,
            asset -> AssetFinanceView.of(asset, disposalDates.get(asset.getId()), today)));
    }

    private BatchFinanceView batchFinance(AssetBatch batch, ActorScope scope, LocalDate today) {
        return canViewFinance(scope, FinanceTarget.ASSET_BATCH, batch.getManagingUnitId())
            ? BatchFinanceView.of(batch, today)
            : null;
    }

    // Tài chính so ĐƠN VỊ QUẢN LÝ - không tính đơn vị sử dụng / SELF
    private boolean canViewFinance(ActorScope scope, FinanceTarget target, UUID managingUnitId) {
        return financeAccess.canView(scope, target, managingUnitId, false);
    }

    // Tác động chỉ so đơn vị quản lý: "xem được" đã chứng minh bằng truy vấn có phạm vi
    private AssetFacts factsOf(ActorScope scope, FinanceTarget target, UUID managingUnitId, boolean readOnly,
                                      boolean hasMovementsBeyondBirth) {
        return new AssetFacts(readOnly, hasMovementsBeyondBirth,
            scope.covers(Permission.ASSET_TECH_EDIT, managingUnitId),
            scope.covers(Permission.ASSET_CREATE, managingUnitId),
            canViewFinance(scope, target, managingUnitId) && financeAccess.canEdit(scope, target, managingUnitId));
    }

    private LocalDate today() {
        return LocalDate.now(clock);
    }

    private static AssetView assetView(Asset asset, Map<UUID, AssetTypeRef> types, Map<UUID, SupplierRef> suppliers,
                                       OrgTree tree, List<AssetAction> allowedActions, AssetFinanceView finance) {
        return new AssetView(asset, typeOf(types, asset.getAssetTypeId()), supplierOf(suppliers, asset.getSupplierId()),
            AssetUnitRef.of(tree, asset.getManagingUnitId()), allowedActions, finance);
    }

    private static BatchView batchView(AssetBatch batch, Map<UUID, AssetTypeRef> types,
                                       Map<UUID, SupplierRef> suppliers, OrgTree tree, BatchRef splitFrom,
                                       List<BatchAction> allowedActions, BatchFinanceView finance) {
        return new BatchView(batch, typeOf(types, batch.getAssetTypeId()), supplierOf(suppliers, batch.getSupplierId()),
            AssetUnitRef.of(tree, batch.getManagingUnitId()), splitFrom, allowedActions, finance);
    }

    // Khóa ngoại bảo đảm có; phòng hờ dữ liệu SQL tay
    private static AssetTypeRef typeOf(Map<UUID, AssetTypeRef> types, UUID typeId) {
        return types.getOrDefault(typeId, new AssetTypeRef(typeId, null, null));
    }

    private static SupplierRef supplierOf(Map<UUID, SupplierRef> suppliers, UUID supplierId) {
        return suppliers.getOrDefault(supplierId, new SupplierRef(supplierId, null, null, null));
    }

    private static <T> Set<UUID> idsOf(Collection<T> items, Function<T, UUID> getter) {
        return items.stream().map(getter).collect(Collectors.toSet());
    }
}
