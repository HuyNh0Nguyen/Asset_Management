package com.training.assetmanagement.asset.web;

import com.training.assetmanagement.asset.domain.*;
import com.training.assetmanagement.asset.service.*;
import com.training.assetmanagement.asset.web.dto.request.CreateAssetRequest;
import com.training.assetmanagement.asset.web.dto.request.UpdateAssetFinanceRequest;
import com.training.assetmanagement.asset.web.dto.request.UpdateAssetRequest;
import com.training.assetmanagement.asset.web.dto.response.AssetDetailResponse;
import com.training.assetmanagement.asset.web.dto.response.AssetListItemResponse;
import com.training.assetmanagement.asset.web.mapper.AssetResponseMapper;
import com.training.assetmanagement.shared.web.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping(ApiPath.ASSETS)
@Tag(name = ApiTag.ASSETS)
@RequiredArgsConstructor
public class AssetController {

    private final AssetQueryService assetQueryService;
    private final AssetService assetService;
    private final AssetDeletionService assetDeletionService;
    private final ManagingUnitService managingUnitService;
    private final AssetFinanceService assetFinanceService;

    // sort: code | name | serialNumber | warrantyExpiryDate | createdAt | originalCost; mặc định createdAt giảm dần.
    // originalCost / financeRecorded cần ASSET_FINANCE_VIEW, kết quả thu hẹp về dòng được xem tài chính
    @GetMapping
    @PreAuthorize(ApiAuthority.ASSET_VIEW)
    @Operation(operationId = "listAssets", summary = "Search serial assets within the viewer scope")
    public PageResponse<AssetListItemResponse> list(
        @RequestParam(required = false) String q,
        @RequestParam(required = false) UUID assetTypeId,
        @RequestParam(required = false) AssetStatus status,
        @RequestParam(required = false) UUID managingUnitId,
        @RequestParam(required = false) UUID supplierId,
        @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate warrantyFrom,
        @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate warrantyTo,
        @RequestParam(name = AssetQueryParam.ATTR, required = false) List<String> attr,
        @RequestParam(name = AssetQueryParam.FINANCE_RECORDED, required = false) Boolean financeRecorded,
        @ParameterObject @PageableDefault(size = PageDefaults.DEFAULT_SIZE) Pageable pageable
    ) {
        AssetFilter filter = new AssetFilter(q, assetTypeId, status, managingUnitId, supplierId, warrantyFrom,
            warrantyTo, AttributeCriterion.parseAll(attr), financeRecorded);
        return PageResponse.from(assetQueryService.list(filter, pageable), AssetResponseMapper::toListItem);
    }

    // Khai trước BY_ID
    @GetMapping(ApiPath.MANAGING_UNIT_OPTIONS)
    @PreAuthorize(ApiAuthority.ASSET_CREATE)
    @Operation(operationId = "listManagingUnitOptions", summary = "Org units the caller may register assets into")
    public List<UUID> managingUnitOptions() {
        return managingUnitService.options();
    }

    @GetMapping(ApiPath.BY_ID)
    @PreAuthorize(ApiAuthority.ASSET_VIEW)
    @Operation(operationId = "getAsset", summary = "Get a serial asset")
    public AssetDetailResponse get(@PathVariable UUID id) {
        return AssetResponseMapper.toDetail(assetQueryService.get(id));
    }

    @PostMapping
    @PreAuthorize(ApiAuthority.ASSET_CREATE)
    @Operation(operationId = "createAsset", summary = "Register a serial asset")
    public AssetDetailResponse create(@Valid @RequestBody CreateAssetRequest request) {
        AssetInput input = AssetInput.of(request.name(), request.serialNumber(), request.manufacturer(),
            request.supplierId(), request.warrantyExpiryDate(), request.attributes(), request.technicalNote());
        return AssetResponseMapper.toDetail(assetService.create(request.assetTypeId(), request.managingUnitId(), input));
    }

    @PutMapping(ApiPath.BY_ID)
    @PreAuthorize(ApiAuthority.ASSET_TECH_EDIT)
    @Operation(operationId = "updateAsset", summary = "Replace technical fields of a serial asset")
    public AssetDetailResponse update(@PathVariable UUID id, @Valid @RequestBody UpdateAssetRequest request) {
        AssetInput input = AssetInput.of(request.name(), request.serialNumber(), request.manufacturer(),
            request.supplierId(), request.warrantyExpiryDate(), request.attributes(), request.technicalNote());
        return AssetResponseMapper.toDetail(assetService.update(id, input));
    }

    @PutMapping(ApiPath.FINANCE)
    @PreAuthorize(ApiAuthority.ASSET_FINANCE_EDIT)
    @Operation(operationId = "updateAssetFinance", summary = "Record or revise the finance group of a serial asset")
    public AssetDetailResponse updateFinance(@PathVariable UUID id,
                                             @Valid @RequestBody UpdateAssetFinanceRequest request) {
        FinanceInput input = FinanceInput.of(request.originalCost(), request.depreciationStartDate(),
            request.depreciationMonths(), request.invoiceNumber());
        return AssetResponseMapper.toDetail(assetFinanceService.updateAsset(id, input));
    }

    @DeleteMapping(ApiPath.BY_ID)
    @PreAuthorize(ApiAuthority.ASSET_CREATE)
    @Operation(operationId = "deleteAsset", summary = "Delete a mistakenly registered serial asset")
    public void delete(@PathVariable UUID id) {
        assetDeletionService.deleteAsset(id);
    }
}
