package com.training.assetmanagement.catalog.web;

import com.training.assetmanagement.catalog.service.AttributeDefinitionService;
import com.training.assetmanagement.catalog.web.dto.request.CreateAttributeDefinitionRequest;
import com.training.assetmanagement.catalog.web.dto.request.UpdateAttributeDefinitionRequest;
import com.training.assetmanagement.catalog.web.dto.response.AttributeDefinitionResponse;
import com.training.assetmanagement.catalog.web.dto.response.AttributeUsageResponse;
import com.training.assetmanagement.catalog.web.mapper.CatalogResponseMapper;
import com.training.assetmanagement.shared.web.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

// Không có DELETE - gọi DELETE -> 405 METHOD_NOT_ALLOWED
@RestController
@RequestMapping(ApiPath.ASSET_TYPES)
@Tag(name = ApiTag.CATALOG)
@RequiredArgsConstructor
public class AttributeDefinitionController {

    private final AttributeDefinitionService attributeDefinitionService;

    // Trả trọn danh sách (cấu hình con của MỘT loại, form cần đủ) - không phân trang
    @GetMapping(ApiPath.ASSET_TYPE_ATTRIBUTES)
    @Operation(operationId = "listAttributeDefinitions", summary = "List attribute definitions of an asset type")
    public List<AttributeDefinitionResponse> listAttributeDefinitions(@PathVariable UUID assetTypeId) {
        return attributeDefinitionService.list(assetTypeId).stream()
            .map(CatalogResponseMapper::toAttributeResponse)
            .toList();
    }

    @PostMapping(ApiPath.ASSET_TYPE_ATTRIBUTES)
    @PreAuthorize(ApiAuthority.CATALOG_MANAGE)
    @Operation(operationId = "createAttributeDefinition", summary = "Add an attribute definition")
    public AttributeDefinitionResponse create(@PathVariable UUID assetTypeId,
                                              @Valid @RequestBody CreateAttributeDefinitionRequest request) {
        return CatalogResponseMapper.toAttributeResponse(
            attributeDefinitionService.create(assetTypeId, request.code(), CatalogResponseMapper.toDraft(request))
        );
    }

    @PutMapping(ApiPath.ASSET_TYPE_ATTRIBUTE)
    @PreAuthorize(ApiAuthority.CATALOG_MANAGE)
    @Operation(operationId = "updateAttributeDefinition", summary = "Update an attribute definition")
    public AttributeDefinitionResponse update(@PathVariable UUID assetTypeId, @PathVariable UUID attributeId,
                                              @Valid @RequestBody UpdateAttributeDefinitionRequest request) {
        return CatalogResponseMapper.toAttributeResponse(
            attributeDefinitionService.update(assetTypeId, attributeId, CatalogResponseMapper.toDraft(request))
        );
    }

    @GetMapping(ApiPath.ASSET_TYPE_ATTRIBUTE_USAGE)
    @PreAuthorize(ApiAuthority.CATALOG_MANAGE)
    @Operation(operationId = "getAttributeUsage", summary = "Show who carries values of the attribute")
    public AttributeUsageResponse usage(@PathVariable UUID assetTypeId, @PathVariable UUID attributeId) {
        return CatalogResponseMapper.toAttributeUsageResponse(attributeDefinitionService.usage(assetTypeId, attributeId));
    }

    @PostMapping(ApiPath.ASSET_TYPE_ATTRIBUTE_DEACTIVATE)
    @PreAuthorize(ApiAuthority.CATALOG_MANAGE)
    @Operation(operationId = "deactivateAttributeDefinition", summary = "Deactivate an attribute definition")
    public void deactivate(@PathVariable UUID assetTypeId, @PathVariable UUID attributeId) {
        attributeDefinitionService.deactivate(assetTypeId, attributeId);
    }

    @PostMapping(ApiPath.ASSET_TYPE_ATTRIBUTE_REACTIVATE)
    @PreAuthorize(ApiAuthority.CATALOG_MANAGE)
    @Operation(operationId = "reactivateAttributeDefinition", summary = "Reactivate an attribute definition")
    public void reactivate(@PathVariable UUID assetTypeId, @PathVariable UUID attributeId) {
        attributeDefinitionService.reactivate(assetTypeId, attributeId);
    }
}
