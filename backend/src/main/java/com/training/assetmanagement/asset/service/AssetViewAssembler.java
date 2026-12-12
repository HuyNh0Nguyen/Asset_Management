package com.training.assetmanagement.asset.service;

import com.training.assetmanagement.access.domain.Permission;
import com.training.assetmanagement.access.service.ActorScope;
import com.training.assetmanagement.asset.domain.*;
import com.training.assetmanagement.asset.repository.AssetBatchRepository;
import com.training.assetmanagement.catalog.domain.AssetTypeRef;
import com.training.assetmanagement.catalog.domain.SupplierRef;
import com.training.assetmanagement.catalog.service.CatalogLookupService;
import com.training.assetmanagement.organization.domain.OrgTree;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

// Ghép tài sản / lô với tên loại, nhà cung cấp, đơn vị - một truy vấn mỗi loại tham chiếu cho cả trang
@Component
@RequiredArgsConstructor
public class AssetViewAssembler {

    private final CatalogLookupService catalogLookupService;
    private final AssetBatchRepository assetBatchRepository;

    // Danh sách không tính allowedActions (mỗi dòng sẽ thêm một truy vấn biến động)
    public Page<AssetView> assetPage(Page<Asset> page, OrgTree tree) {
        List<Asset> assets = page.getContent();
        Map<UUID, AssetTypeRef> types = catalogLookupService.typeRefs(idsOf(assets, Asset::getAssetTypeId));
        Map<UUID, SupplierRef> suppliers = catalogLookupService.supplierRefs(idsOf(assets, Asset::getSupplierId));
        return page.map(asset -> assetView(asset, types, suppliers, tree, List.of()));
    }

    public AssetView assetDetail(Asset asset, ActorScope scope, boolean hasMovementsBeyondBirth) {
        Map<UUID, AssetTypeRef> types = catalogLookupService.typeRefs(Set.of(asset.getAssetTypeId()));
        Map<UUID, SupplierRef> suppliers = catalogLookupService.supplierRefs(Set.of(asset.getSupplierId()));
        AssetFacts facts = factsOf(scope, asset.getManagingUnitId(), asset.isReadOnly(), hasMovementsBeyondBirth);
        return assetView(asset, types, suppliers, scope.getTree(), AssetRules.allowedActions(facts));
    }

    public BatchView batchDetail(AssetBatch batch, ActorScope scope, boolean hasMovementsBeyondBirth) {
        Map<UUID, AssetTypeRef> types = catalogLookupService.typeRefs(Set.of(batch.getAssetTypeId()));
        Map<UUID, SupplierRef> suppliers = catalogLookupService.supplierRefs(Set.of(batch.getSupplierId()));
        AssetFacts facts = factsOf(scope, batch.getManagingUnitId(), batch.isReadOnly(), hasMovementsBeyondBirth);
        BatchRef splitFrom = batch.getSplitFromBatchId() == null ? null : new BatchRef(batch.getSplitFromBatchId(),
            assetBatchRepository.findCodeById(batch.getSplitFromBatchId()).orElse(null));
        return batchView(batch, types, suppliers, scope.getTree(), splitFrom, BatchRules.allowedActions(facts));
    }

    public Page<BatchGroupView> groupPage(Page<BatchGroup> page, OrgTree tree) {
        List<BatchGroup> groups = page.getContent();
        List<AssetBatch> batches = groups.stream().flatMap(group -> group.batches().stream()).toList();
        Map<UUID, AssetTypeRef> types = catalogLookupService.typeRefs(idsOf(groups, BatchGroup::assetTypeId));
        Map<UUID, SupplierRef> suppliers = catalogLookupService.supplierRefs(idsOf(batches, AssetBatch::getSupplierId));
        return page.map(group -> new BatchGroupView(group, typeOf(types, group.assetTypeId()), group.batches().stream()
            .map(batch -> batchView(batch, types, suppliers, tree, null, List.of()))
            .toList()));
    }

    // Tác động chỉ so đơn vị quản lý: "xem được" đã chứng minh bằng truy vấn có phạm vi
    private static AssetFacts factsOf(ActorScope scope, UUID managingUnitId, boolean readOnly,
                                      boolean hasMovementsBeyondBirth) {
        return new AssetFacts(readOnly, hasMovementsBeyondBirth,
            scope.covers(Permission.ASSET_TECH_EDIT, managingUnitId),
            scope.covers(Permission.ASSET_CREATE, managingUnitId));
    }

    private static AssetView assetView(Asset asset, Map<UUID, AssetTypeRef> types, Map<UUID, SupplierRef> suppliers,
                                       OrgTree tree, List<AssetAction> allowedActions) {
        return new AssetView(asset, typeOf(types, asset.getAssetTypeId()), supplierOf(suppliers, asset.getSupplierId()),
            AssetUnitRef.of(tree, asset.getManagingUnitId()), allowedActions);
    }

    private static BatchView batchView(AssetBatch batch, Map<UUID, AssetTypeRef> types,
                                       Map<UUID, SupplierRef> suppliers, OrgTree tree, BatchRef splitFrom,
                                       List<BatchAction> allowedActions) {
        return new BatchView(batch, typeOf(types, batch.getAssetTypeId()), supplierOf(suppliers, batch.getSupplierId()),
            AssetUnitRef.of(tree, batch.getManagingUnitId()), splitFrom, allowedActions);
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
