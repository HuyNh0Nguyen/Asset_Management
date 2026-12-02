package com.training.assetmanagement.catalog.web;

import com.training.assetmanagement.catalog.domain.CatalogStatus;
import com.training.assetmanagement.catalog.domain.SupplierFilter;
import com.training.assetmanagement.catalog.service.SupplierQueryService;
import com.training.assetmanagement.catalog.service.SupplierService;
import com.training.assetmanagement.catalog.web.dto.request.CreateSupplierRequest;
import com.training.assetmanagement.catalog.web.dto.request.UpdateSupplierRequest;
import com.training.assetmanagement.catalog.web.dto.response.SupplierOptionResponse;
import com.training.assetmanagement.catalog.web.dto.response.SupplierResponse;
import com.training.assetmanagement.catalog.web.mapper.CatalogResponseMapper;
import com.training.assetmanagement.shared.web.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping(ApiPath.SUPPLIERS)
@Tag(name = ApiTag.CATALOG)
@RequiredArgsConstructor
public class SupplierController {

    private final SupplierQueryService supplierQueryService;
    private final SupplierService supplierService;

    // sort: code | name | createdAt; mặc định name tăng dần
    @GetMapping
    @PreAuthorize(ApiAuthority.CATALOG_MANAGE)
    @Operation(operationId = "listSuppliers", summary = "Search suppliers with filters and paging")
    public PageResponse<SupplierResponse> list(@RequestParam(required = false) String q,
                                               @RequestParam(required = false) CatalogStatus status,
                                               @ParameterObject @PageableDefault(size = PageDefaults.DEFAULT_SIZE)
                                               Pageable pageable) {
        return PageResponse.from(supplierQueryService.list(new SupplierFilter(q, status), pageable),
            CatalogResponseMapper::toSupplierResponse);
    }

    // Khai trước BY_ID cho rõ ý; mọi người đã đăng nhập (bộ chọn của form tài sản, bảo trì)
    @GetMapping(ApiPath.OPTIONS)
    @Operation(operationId = "listSupplierOptions", summary = "List all suppliers in compact form for pickers")
    public List<SupplierOptionResponse> listOptions() {
        return supplierQueryService.listOptions().stream().map(CatalogResponseMapper::toSupplierOptionResponse).toList();
    }

    @GetMapping(ApiPath.BY_ID)
    @PreAuthorize(ApiAuthority.CATALOG_MANAGE)
    @Operation(operationId = "getSupplier", summary = "Get a supplier")
    public SupplierResponse get(@PathVariable UUID id) {
        return CatalogResponseMapper.toSupplierResponse(supplierQueryService.get(id));
    }

    @PostMapping
    @PreAuthorize(ApiAuthority.CATALOG_MANAGE)
    @Operation(operationId = "createSupplier", summary = "Create a supplier")
    public SupplierResponse create(@Valid @RequestBody CreateSupplierRequest request) {
        return CatalogResponseMapper.toSupplierResponse(
            supplierService.create(request.code(), CatalogResponseMapper.toProfile(request))
        );
    }

    @PutMapping(ApiPath.BY_ID)
    @PreAuthorize(ApiAuthority.CATALOG_MANAGE)
    @Operation(operationId = "updateSupplier", summary = "Update a supplier")
    public SupplierResponse update(@PathVariable UUID id, @Valid @RequestBody UpdateSupplierRequest request) {
        return CatalogResponseMapper.toSupplierResponse(supplierService.update(id, CatalogResponseMapper.toProfile(request)));
    }

    @PostMapping(ApiPath.DEACTIVATE)
    @PreAuthorize(ApiAuthority.CATALOG_MANAGE)
    @Operation(operationId = "deactivateSupplier", summary = "Deactivate a supplier")
    public void deactivate(@PathVariable UUID id) {
        supplierService.deactivate(id);
    }

    @PostMapping(ApiPath.REACTIVATE)
    @PreAuthorize(ApiAuthority.CATALOG_MANAGE)
    @Operation(operationId = "reactivateSupplier", summary = "Reactivate a supplier")
    public void reactivate(@PathVariable UUID id) {
        supplierService.reactivate(id);
    }

    @DeleteMapping(ApiPath.BY_ID)
    @PreAuthorize(ApiAuthority.CATALOG_MANAGE)
    @Operation(operationId = "deleteSupplier", summary = "Delete a supplier that was never referenced")
    public void delete(@PathVariable UUID id) {
        supplierService.delete(id);
    }
}
