package com.training.assetmanagement.catalog.web;

import com.training.assetmanagement.catalog.domain.CatalogStatus;
import com.training.assetmanagement.catalog.service.AssetTypeService;
import com.training.assetmanagement.catalog.web.dto.request.CreateAssetTypeRequest;
import com.training.assetmanagement.catalog.web.dto.request.UpdateAssetTypeFinanceRequest;
import com.training.assetmanagement.catalog.web.dto.request.UpdateAssetTypeRequest;
import com.training.assetmanagement.catalog.web.dto.response.AssetTypeResponse;
import com.training.assetmanagement.catalog.web.mapper.CatalogResponseMapper;
import com.training.assetmanagement.shared.web.ApiAuthority;
import com.training.assetmanagement.shared.web.ApiPath;
import com.training.assetmanagement.shared.web.ApiTag;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

// Đọc mở cho mọi người đã đăng nhập (dữ liệu tham chiếu); ghi cần CATALOG_MANAGE, riêng tài chính cần ASSET_FINANCE_EDIT
@RestController
@RequestMapping(ApiPath.ASSET_TYPES)
@Tag(name = ApiTag.CATALOG)
@RequiredArgsConstructor
public class AssetTypeController {

    private final AssetTypeService assetTypeService;

    // Trọn danh sách (vài chục dòng, không RankController) - gồm cả loại ngừng dùng cho bộ lọc tra cứu.
    // usage chỉ khi có CATALOG_MANAGE; finance chỉ khi có ASSET_FINANCE_VIEW ở bất kỳ phạm vi
    @GetMapping
    @Operation(operationId = "listAssetTypes", summary = "List asset types (usage only for catalog managers)")
    public List<AssetTypeResponse> list(@RequestParam(required = false) CatalogStatus status) {
        return assetTypeService.list(status).stream().map(CatalogResponseMapper::toAssetTypeResponse).toList();
    }

    @GetMapping(ApiPath.BY_ID)
    @Operation(operationId = "getAssetType", summary = "Get an asset type")
    public AssetTypeResponse get(@PathVariable UUID id) {
        return CatalogResponseMapper.toAssetTypeResponse(assetTypeService.get(id));
    }

    @PostMapping
    @PreAuthorize(ApiAuthority.CATALOG_MANAGE)
    @Operation(operationId = "createAssetType", summary = "Create an asset type")
    public AssetTypeResponse create(@Valid @RequestBody CreateAssetTypeRequest request) {
        return CatalogResponseMapper.toAssetTypeResponse(
            assetTypeService.create(request.code(), CatalogResponseMapper.toDraft(request))
        );
    }

    @PutMapping(ApiPath.BY_ID)
    @PreAuthorize(ApiAuthority.CATALOG_MANAGE)
    @Operation(operationId = "updateAssetType", summary = "Update an asset type (tracking mode locked once used)")
    public AssetTypeResponse update(@PathVariable UUID id, @Valid @RequestBody UpdateAssetTypeRequest request) {
        return CatalogResponseMapper.toAssetTypeResponse(assetTypeService.update(id, CatalogResponseMapper.toDraft(request)));
    }

    // Không cần CATALOG_MANAGE (Kế toán nhập)
    @PutMapping(ApiPath.FINANCE)
    @PreAuthorize(ApiAuthority.ASSET_FINANCE_EDIT)
    @Operation(operationId = "updateAssetTypeFinance", summary = "Set the finance parameters of an asset type")
    public AssetTypeResponse updateFinance(@PathVariable UUID id,
                                           @Valid @RequestBody UpdateAssetTypeFinanceRequest request) {
        return CatalogResponseMapper.toAssetTypeResponse(
            assetTypeService.updateFinance(id, CatalogResponseMapper.toFinance(request))
        );
    }

    @PostMapping(ApiPath.DEACTIVATE)
    @PreAuthorize(ApiAuthority.CATALOG_MANAGE)
    @Operation(operationId = "deactivateAssetType", summary = "Deactivate an asset type")
    public void deactivate(@PathVariable UUID id) {
        assetTypeService.deactivate(id);
    }

    @PostMapping(ApiPath.REACTIVATE)
    @PreAuthorize(ApiAuthority.CATALOG_MANAGE)
    @Operation(operationId = "reactivateAssetType", summary = "Reactivate an asset type")
    public void reactivate(@PathVariable UUID id) {
        assetTypeService.reactivate(id);
    }

    @DeleteMapping(ApiPath.BY_ID)
    @PreAuthorize(ApiAuthority.CATALOG_MANAGE)
    @Operation(operationId = "deleteAssetType", summary = "Delete an asset type that was never used")
    public void delete(@PathVariable UUID id) {
        assetTypeService.delete(id);
    }
}
